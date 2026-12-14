package com.example.aquacontrol.data.offline

import android.content.Context
import androidx.room.withTransaction
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.data.AppDatabase
import com.example.aquacontrol.data.flushing.FotosFlushing
import com.example.aquacontrol.data.flushing.remote.FlushingRemotoDto
import com.example.aquacontrol.data.temperatura.local.MedicionTemperaturaEntity
import com.example.aquacontrol.data.temperatura.remote.aDtoRemoto
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class OfflineQueue(private val context: Context, private val db: AppDatabase, private val cuenta: AuthSessionManager.Cuenta) {
    private val gson = Gson()
    private fun verificar() { check(AuthSessionManager.cuentaVigente() == cuenta && cuenta.rol == "ROLE_OPERARIO") { "Sesión o permiso no vigente." } }
    suspend fun temperatura(entity: MedicionTemperaturaEntity): MedicionTemperaturaEntity {
        verificar()
        val uuid = UUID.randomUUID().toString()
        val dto = entity.aDtoRemoto(id=null, observacionParaCrear="Registro manual desde AquaControl").copy(operacionId=uuid)
        val saved = db.withTransaction {
            val id = db.medicionTemperaturaDao().insertarMedicion(entity)
            db.offlineDao().insertar(OperacionPendiente(uuid,"TEMPERATURA",dto.lineaId,gson.toJson(dto),System.currentTimeMillis(),idLocal=id))
            entity.copy(id=id)
        }
        programarSinInvalidarGuardado()
        return saved
    }
    suspend fun flushing(dto: FlushingRemotoDto, foto: String?) {
        verificar()
        val uuid = UUID.randomUUID().toString()
        // Copia privada independiente del formulario, para que cambiar de pantalla no borre la evidencia.
        val copia = withContext(Dispatchers.IO) {
            foto?.let {
                val origen = requireNotNull(FotosFlushing.obtenerArchivo(context,it))
                val destino = FotosFlushing.crearArchivo(context)
                origen.copyTo(destino,overwrite=true); destino.name
            }
        }
        db.offlineDao().insertar(OperacionPendiente(uuid,"FLUSHING",dto.lineaId,gson.toJson(dto.copy(operacionId=uuid)),System.currentTimeMillis(),foto=copia))
        programarSinInvalidarGuardado()
    }
    private fun programarSinInvalidarGuardado() {
        runCatching { SyncWorker.programar(context,cuenta.scope) }.onFailure {
            android.util.Log.w("AquaOffline", "Registro local guardado; no se pudo programar el envío", it)
        }
    }
    suspend fun <T> transaccionLocal(block: suspend () -> T): T = db.withTransaction { block() }
    suspend fun esPendiente(id: Long) = db.offlineDao().pendienteTemperatura(id) != null
}
