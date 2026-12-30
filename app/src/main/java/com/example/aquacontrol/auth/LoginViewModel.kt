package com.example.aquacontrol.auth

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aquacontrol.auth.dto.LoginResponse
import com.example.aquacontrol.auth.remote.esIndisponibilidad
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(val cargando: Boolean = false, val respuesta: LoginResponse? = null,
    val error: String? = null, val cuenta: AuthSessionManager.Cuenta? = null,
    val ofrecerOffline: Boolean = false)

class LoginViewModel(application: Application? = null) : ViewModel() {
    private val repository = AuthRepository()
    private val local by lazy { OfflineCredentials(requireNotNull(application)) }
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()
    fun ingresar(username: String, password: String) {
        if (_uiState.value.cargando) return
        val user = username.trim()
        if (user.isBlank() || password.isBlank()) { _uiState.value = LoginUiState(error="Ingresa usuario y contraseña."); return }
        viewModelScope.launch {
            _uiState.value = LoginUiState(cargando=true)
            try {
                val result = repository.ingresar(user,password)
                val remote = result.getOrNull()
                if (remote != null) {
                    if (remote.rol !in setOf("ROLE_OPERARIO","ROLE_SUPERVISOR","ROLE_ADMIN")) {
                        _uiState.value = LoginUiState(error="Rol no autorizado."); return@launch
                    }
                    val account = if (remote.rol == "ROLE_ADMIN") {
                        // ADMIN nunca obtiene credenciales offline ni una sesión de 24 horas.
                        local.revocar(user)
                        AuthSessionManager.Cuenta(user, remote.rol,
                            OfflineCredentials.scope(com.example.aquacontrol.BuildConfig.BACKEND_URL,user),
                            System.currentTimeMillis()+remote.expiresIn*1000L)
                    } else try { local.habilitar(user,password,remote.rol) }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) {
                        // Si Keystore no está disponible, online sigue funcionando sin crear acceso offline.
                        local.revocar(user)
                        AuthSessionManager.Cuenta(user,remote.rol,
                            OfflineCredentials.scope(com.example.aquacontrol.BuildConfig.BACKEND_URL,user),
                            System.currentTimeMillis()+remote.expiresIn*1000L)
                    }
                    _uiState.value = LoginUiState(respuesta=remote,cuenta=account)
                } else {
                    val e = requireNotNull(result.exceptionOrNull())
                    android.util.Log.e(
                        "AQUA_AUTH",
                        "URL: ${com.example.aquacontrol.BuildConfig.BACKEND_URL}" +
                                " | Tipo: ${e.javaClass.simpleName}" +
                                " | Mensaje: ${e.message}"
                    )
                    if (e is LoginHttpError && e.status in listOf(401,403)) local.revocar(user)
                    if (esIndisponibilidad(e) || (e is LoginHttpError && e.status in 500..599)) {
                        val account = local.verificar(user,password)
                        _uiState.value = if (account != null) LoginUiState(cuenta=account, ofrecerOffline=true,
                            error="No se pudo conectar con el servidor. Credenciales locales verificadas.")
                        else LoginUiState(error="Servidor no disponible. Acceso offline no habilitado, vencido o credenciales inválidas. Se requiere conexión inicial.")
                    } else _uiState.value = LoginUiState(error=e.message ?: "No fue posible iniciar sesión.")
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _uiState.value = LoginUiState(error=e.message ?: "No fue posible verificar las credenciales.") }
        }
    }
    fun aceptarOffline() { _uiState.value = _uiState.value.copy(ofrecerOffline=false) }
    fun limpiarResultado() { _uiState.value = LoginUiState() }
}
