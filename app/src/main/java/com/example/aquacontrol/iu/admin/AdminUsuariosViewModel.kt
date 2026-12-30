package com.example.aquacontrol.iu.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aquacontrol.auth.AuthSessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUsuariosEstado(
    val usuarios: List<UsuarioGestion> = emptyList(),
    val ocupado: Boolean = false, val disponible: Boolean = false,
    val error: String? = null, val aviso: String? = null
)

class AdminUsuariosViewModel(cuenta: AuthSessionManager.Cuenta) : ViewModel() {
    private val repository = UsuariosRepository(cuenta)
    private val _estado = MutableStateFlow(AdminUsuariosEstado())
    val estado = _estado.asStateFlow()

    fun cargar() = ejecutar(null) { listar() }
    fun crear(datos: CrearUsuario) = ejecutar("Usuario creado.") { crear(datos); listar() }
    fun actualizar(id: Long, datos: ActualizarUsuario) =
        ejecutar("Usuario actualizado.") { actualizar(id, datos); listar() }
    fun desactivar(id: Long) = ejecutar("Usuario desactivado.") { desactivar(id); listar() }
    fun reset(id: Long, password: String) =
        ejecutar("Contraseña restablecida.") { reset(id, ResetClave(password)); listar() }

    private fun ejecutar(aviso: String?, accion: suspend AdminUsuariosApi.() -> List<UsuarioGestion>) {
        if (_estado.value.ocupado) return
        _estado.value = _estado.value.copy(ocupado = true, error = null, aviso = null)
        viewModelScope.launch {
            try {
                val usuarios = repository.ejecutar(accion = accion)
                _estado.value = AdminUsuariosEstado(usuarios, disponible = true, aviso = aviso)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // No persistir ni mostrar datos antiguos como si fueran actuales.
                _estado.value = AdminUsuariosEstado(error = mensajeUsuarios(e))
            }
        }
    }
}
