
package com.example.aquacontrol.auth

import com.example.aquacontrol.auth.dto.LoginResponse

/**
 * Administra el JWT de la sesión activa.
 * No guarda credenciales ni persiste el token en disco.
 */
object AuthSessionManager {

    data class Cuenta(val usuario: String, val rol: String, val scope: String, val vence: Long)
    private val _cuenta = kotlinx.coroutines.flow.MutableStateFlow<Cuenta?>(null)
    val cuenta: kotlinx.coroutines.flow.StateFlow<Cuenta?> = _cuenta
    private val _sinConexion = kotlinx.coroutines.flow.MutableStateFlow(false)
    val sinConexion: kotlinx.coroutines.flow.StateFlow<Boolean> = _sinConexion

    @Synchronized
    fun activar(cuenta: Cuenta, respuesta: LoginResponse?) {
        require(cuenta.rol != "ROLE_ADMIN" || respuesta?.rol == "ROLE_ADMIN") {
            "ADMIN requiere autenticación online."
        }
        limpiarSesion()
        if (respuesta != null) guardarSesion(respuesta)
        _cuenta.value = cuenta
        _sinConexion.value = respuesta == null
    }

    // Configurado con el contexto de aplicación: elimina solo el verificador del usuario.
    @Volatile
    var revocarOffline: ((String) -> Unit)? = null

    @Synchronized
    fun requiereReautenticacion(cuenta: Cuenta?, token: String?) {
        if (_cuenta.value == cuenta && accessToken == token && token != null) {
            // El servidor ha rechazado esta sesión: no degradar a modo offline.
            try {
                if (cuenta != null) revocarOffline?.invoke(cuenta.usuario)
            } finally {
                limpiarSesion()
            }
        }
    }
    fun informarConexion(disponible: Boolean) { _sinConexion.value = !disponible }
    fun cuentaVigente(): Cuenta? = _cuenta.value?.takeIf { System.currentTimeMillis() < it.vence }

    @Volatile
    private var accessToken: String? = null

    @Volatile
    private var expiresAtMillis: Long = 0L

    @Volatile
    private var rol: String? = null

    @Synchronized
    fun guardarSesion(respuesta: LoginResponse) {
        require(respuesta.accessToken.isNotBlank()) {
            "El JWT no puede estar vacío."
        }

        require(respuesta.tokenType.equals("Bearer", ignoreCase = true)) {
            "Tipo de token no compatible."
        }

        require(respuesta.expiresIn > 0) {
            "El JWT debe tener una duración válida."
        }

        accessToken = respuesta.accessToken
        rol = respuesta.rol

        expiresAtMillis = System.currentTimeMillis() +
                respuesta.expiresIn * 1000L
    }

    @Synchronized
    fun obtenerToken(): String? {
        if (System.currentTimeMillis() >= expiresAtMillis) {
            accessToken = null
            return null
        }

        return accessToken
    }

    @Synchronized
    fun obtenerRol(): String? {
        return if (obtenerToken() != null) rol else null
    }

    @Synchronized
    fun limpiarSesion() {
        accessToken = null
        expiresAtMillis = 0L
        rol = null
        _cuenta.value = null
        _sinConexion.value = false
    }
}
