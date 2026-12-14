package com.example.aquacontrol.data.offline

import android.content.Context
import androidx.room.withTransaction
import androidx.work.*
import com.example.aquacontrol.BuildConfig
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.auth.remote.AuthApiClient
import com.example.aquacontrol.auth.remote.esIndisponibilidad
import com.example.aquacontrol.data.AppDatabase
import com.example.aquacontrol.data.flushing.remote.*
import com.example.aquacontrol.data.remote.*
import com.example.aquacontrol.data.temperatura.remote.aEntidadLocal
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = mutex.withLock { procesar() }

    private suspend fun procesar(): Result {
        val scope = inputData.getString("scope") ?: return Result.failure()
        val cuenta = AuthSessionManager.cuentaVigente()?.takeIf { it.scope == scope && it.rol == "ROLE_OPERARIO" } ?: return Result.success()
        val token = AuthSessionManager.obtenerToken() ?: return Result.success() // reautenticar; nunca guardar JWT en disco
        val db = AppDatabase.getInstance(applicationContext,scope)
        val dao = db.offlineDao()
        val client = AuthApiClient(BuildConfig.BACKEND_URL,token)
        val temp = client.crearServicio(AquaControlApiService::class.java)
        val flush = client.crearServicio(FlushingApiService::class.java)
        val gson = Gson()
        var transitorio = false
        val pendientes = dao.pendientes()
        if (pendientes.isEmpty()) return Result.success()
        for (op in pendientes) {
            if (AuthSessionManager.cuentaVigente() != cuenta || AuthSessionManager.obtenerToken() != token) return Result.success()
            var fila = op
            try {
                when (op.tipo) {
                    "TEMPERATURA" -> {
                        val dto = gson.fromJson(op.json,TemperaturaRemotaDto::class.java)
                        val remota = temp.crearTemperatura(dto).aEntidadLocal()
                        require(remota.lineaId.toLong() == op.lineaId)
                        db.withTransaction {
                            val tdao = db.medicionTemperaturaDao()
                            val id = requireNotNull(op.idLocal)
                            val duplicado = tdao.obtenerPorIdServidor(requireNotNull(remota.idServidor))
                            if (duplicado != null && duplicado.id != id) tdao.eliminarPorIdLocal(duplicado.id)
                            check(tdao.actualizarMedicion(remota.copy(id=id)) == 1)
                            dao.actualizar(op.copy(idRemoto=remota.idServidor,estado="SYNCED",motivo=null))
                        }
                    }
                    "FLUSHING" -> {
                        val dto = gson.fromJson(op.json,FlushingRemotoDto::class.java)
                        val remoto = if (op.idRemoto == null) flush.crear(dto) else flush.obtener(op.idRemoto)
                        val id = requireNotNull(remoto.id)
                        require(id > 0 && remoto.lineaId == op.lineaId)
                        fila = op.copy(idRemoto=id)
                        dao.actualizar(fila)
                        if (AuthSessionManager.cuentaVigente() != cuenta || AuthSessionManager.obtenerToken() != token) return Result.success()
                        if (op.foto != null) flush.guardarFoto(id,PreparadorFotoFlushing.preparar(applicationContext,op.foto))
                        db.withTransaction {
                            db.flushingRemotoDao().guardar(remoto.aCopiaLocal(BuildConfig.BACKEND_URL.trimEnd('/'),System.currentTimeMillis(),op.foto))
                            dao.actualizar(fila.copy(estado="SYNCED",motivo=null))
                        }
                    }
                    else -> error("Tipo de operación desconocido")
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val retry = esIndisponibilidad(e) || (e is HttpException && e.code() == 429)
                val auth = e is HttpException && e.code() in listOf(401,403)
                dao.actualizar(fila.copy(estado=if (retry || auth) "RETRY" else "BLOCKED", motivo=if(auth) "Reautentica online" else if(retry) "Servidor no disponible" else "Revisión necesaria: ${e.javaClass.simpleName}${if(e is HttpException) " HTTP ${e.code()}" else ""}"))
                if (auth) { AuthSessionManager.requiereReautenticacion(cuenta,token); return Result.success() }
                if (retry) { if (AuthSessionManager.cuenta.value == cuenta) AuthSessionManager.informarConexion(false); transitorio = true; break }
            }
        }
        if (!transitorio && AuthSessionManager.cuenta.value == cuenta) AuthSessionManager.informarConexion(true)
        return if (transitorio) Result.retry() else Result.success()
    }
    companion object {
        private val mutex = Mutex()
        fun programar(context: Context, scope: String) {
            val input = workDataOf("scope" to scope)
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val manager = WorkManager.getInstance(context)
            val once = OneTimeWorkRequestBuilder<SyncWorker>().setInputData(input).setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS).build()
            manager.enqueueUniqueWork("aqua-sync-$scope",ExistingWorkPolicy.KEEP,once)
            val periodic = PeriodicWorkRequestBuilder<SyncWorker>(15,TimeUnit.MINUTES).setInputData(input).setConstraints(constraints).build()
            manager.enqueueUniquePeriodicWork("aqua-periodic-$scope",ExistingPeriodicWorkPolicy.KEEP,periodic)
        }
    }
}
