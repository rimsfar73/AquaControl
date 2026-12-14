
package com.example.aquacontrol.viewmodel.flushing

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.auth.remote.esIndisponibilidad
import com.example.aquacontrol.data.AppDatabase
import com.example.aquacontrol.data.flushing.remote.PreparadorFotoFlushing
import com.example.aquacontrol.data.offline.OfflineQueue
import com.example.aquacontrol.data.remote.AquaControlApiClient
import com.example.aquacontrol.data.temperatura.remote.aEntidadLocal
import com.example.aquacontrol.repository.data.FlushingRemoteRepository
import kotlinx.coroutines.CancellationException

class RegistrarFlushingViewModelFactory(
    context: Context,
    private val repository: FlushingRemoteRepository,
    private val database: AppDatabase,
    private val offlineQueue: OfflineQueue? = null
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                RegistrarFlushingViewModel::class.java
            )
        ) {

            val viewModel = RegistrarFlushingViewModel(
                repository = repository,
                offlineQueue = offlineQueue,

                prepararFoto = { nombreArchivo ->
                    PreparadorFotoFlushing.preparar(
                        context = appContext,
                        nombreArchivo = nombreArchivo
                    )
                },

                consultarUltimaTemperatura = { lineaId ->

                    // Consultar Room, incluyendo registros
                    // locales pendientes de sincronización.
                    val local = database
                        .medicionTemperaturaDao()
                        .obtenerUltimaMedicionManual(lineaId)

                    // Consultar PostgreSQL solo cuando
                    // exista una sesión online vigente.
                    val remota = if (
                        AuthSessionManager.obtenerToken() == null ||
                        AuthSessionManager.sinConexion.value
                    ) {
                        null
                    } else {
                        try {
                            AquaControlApiClient.service
                                .listarTemperaturas(
                                    lineaId.toLong()
                                )
                                .filter {
                                    it.lineaId == lineaId.toLong()
                                }
                                .map { it.aEntidadLocal() }
                                .filter { it.origen == "MANUAL" }
                                .maxByOrNull { it.fechaHora }

                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            if (!esIndisponibilidad(e)) throw e
                            null
                        }
                    }

                    // Elegir la medición más reciente,
                    // sin importar si es local o remota.
                    if (
                        remota != null &&
                        (
                                local == null ||
                                        remota.fechaHora > local.fechaHora
                                )
                    ) {
                        remota.temperatura
                    } else {
                        local?.temperatura
                    }
                }
            )

            @Suppress("UNCHECKED_CAST")
            return viewModel as T
        }

        throw IllegalArgumentException(
            "ViewModel no reconocido: ${modelClass.name}"
        )
    }
}
