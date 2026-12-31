package com.example.aquacontrol.iu.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aquacontrol.auth.AuthSessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class AdminUsuariosEstado(
    val usuarios: List<UsuarioGestion> = emptyList(),
    val ocupado: Boolean = false, val disponible: Boolean = false,
    val error: String? = null, val aviso: String? = null,
    val sinServidor: Boolean = false
) {
    val puedeModificar: Boolean get() = disponible && !ocupado
}

class AdminUsuariosViewModel(cuenta: AuthSessionManager.Cuenta) : ViewModel() {
    private val repository = UsuariosRepository(cuenta)
    private val _estado = MutableStateFlow(AdminUsuariosEstado())
    val estado = _estado.asStateFlow()
    // Las respuestas de sondeo anteriores a una acción no pueden pisar su resultado.
    private var revision = 0L

    suspend fun comprobarConexion() {
        if (_estado.value.ocupado) return
        val inicio = revision
        try {
            val usuarios = repository.ejecutar { listar() }
            if (inicio != revision || _estado.value.ocupado) return
            val previo = _estado.value
            _estado.value = previo.copy(usuarios = usuarios, disponible = true, sinServidor = false,
                error = if (previo.sinServidor) null else previo.error)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (inicio != revision || _estado.value.ocupado) return
            _estado.value = estadoFallido(e)
        }
    }

    private fun estadoFallido(e: Exception) = AdminUsuariosEstado(
        error = mensajeUsuarios(e),
        sinServidor = e is IOException || (e is HttpException && e.code() in 500..599)
    )

    fun cargar() = ejecutar(null) { listar() }
    fun crear(datos: CrearUsuario) = ejecutar("Usuario creado.") { crear(datos); listar() }
    fun actualizar(id: Long, datos: ActualizarUsuario) =
        ejecutar("Usuario actualizado.") { actualizar(id, datos); listar() }
    fun desactivar(id: Long) = ejecutar("Usuario desactivado.") { desactivar(id); listar() }
    fun reset(id: Long, password: String) =
        ejecutar("Contraseña restablecida.") { reset(id, ResetClave(password)); listar() }

    private fun ejecutar(aviso: String?, accion: suspend AdminUsuariosApi.() -> List<UsuarioGestion>) {
        if (_estado.value.ocupado || (aviso != null && !_estado.value.puedeModificar)) return
        revision++
        _estado.value = _estado.value.copy(ocupado = true, error = null, aviso = null)
        viewModelScope.launch {
            try {
                val usuarios = repository.ejecutar(accion = accion)
                _estado.value = AdminUsuariosEstado(usuarios, disponible = true, aviso = aviso)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // No persistir ni mostrar datos antiguos como si fueran actuales.
                _estado.value = estadoFallido(e)
            }
        }
    }
}
