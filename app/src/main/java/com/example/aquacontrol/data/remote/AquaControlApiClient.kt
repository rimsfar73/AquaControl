package com.example.aquacontrol.data.remote

import com.example.aquacontrol.BuildConfig
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.auth.remote.esIndisponibilidad
import com.example.aquacontrol.data.offline.CatalogoCache
import com.example.aquacontrol.data.offline.OfflineRuntime
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object AquaControlApiClient {
    private val remoto by lazy { ApiClient(BuildConfig.BACKEND_URL).crearServicio(AquaControlApiService::class.java) }
    val service: AquaControlApiService by lazy { CatalogoConCache(remoto) }

    // Preparación inicial: descarga la jerarquía completa, no solo la pantalla visitada.
    suspend fun prepararCatalogo() {
        for (granja in service.listarGranjas()) for (galpon in service.listarGalpones(granja.id)) {
            service.listarLineas(galpon.id)
        }
    }
}

private class CatalogoConCache(private val remoto: AquaControlApiService) : AquaControlApiService by remoto {
    private val gson = Gson()
    private suspend inline fun <reified T> cache(clave: String, noinline consultar: suspend () -> T): T {
        val cuenta = AuthSessionManager.cuentaVigente() ?: return consultar()
        val dao = OfflineRuntime.database(cuenta).offlineDao()
        return try {
            val datos = consultar()
            check(AuthSessionManager.cuentaVigente() == cuenta) { "La sesión cambió." }
            dao.guardarCatalogo(CatalogoCache(clave, gson.toJson(datos), System.currentTimeMillis()))
            datos
        } catch (e: Exception) {
            if (!esIndisponibilidad(e) || AuthSessionManager.cuentaVigente() != cuenta) throw e
            val fila = dao.catalogo(clave) ?: throw java.io.IOException("Sin catálogo descargado. Conéctate al backend primero.", e)
            gson.fromJson(fila.json, object : TypeToken<T>() {}.type)
        }
    }
    override suspend fun listarGranjas() = cache<List<GranjaRemotaDto>>("granjas") { remoto.listarGranjas() }
    override suspend fun listarGalpones(granjaId: Long) = cache<List<GalponRemotoDto>>("galpones:$granjaId") { remoto.listarGalpones(granjaId) }
    override suspend fun listarLineas(galponId: Long): List<LineaRemotaDto> {
        val actual = AuthSessionManager.cuentaVigente()
        val lineas = cache<List<LineaRemotaDto>>("lineas:$galponId") { remoto.listarLineas(galponId) }
        actual?.takeIf { AuthSessionManager.cuentaVigente() == it }?.let { cuenta ->
            val dao = OfflineRuntime.database(cuenta).offlineDao()
            for (linea in lineas) dao.guardarCatalogo(CatalogoCache("linea:${linea.id}", gson.toJson(linea), System.currentTimeMillis()))
        }
        return lineas
    }
    override suspend fun obtenerLineaPorId(id: Long) = cache<LineaRemotaDto>("linea:$id") { remoto.obtenerLineaPorId(id) }
}
