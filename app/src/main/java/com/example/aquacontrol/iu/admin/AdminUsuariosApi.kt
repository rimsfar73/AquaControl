package com.example.aquacontrol.iu.admin

import com.example.aquacontrol.BuildConfig
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.auth.remote.AuthApiClient
import com.example.aquacontrol.auth.remote.SinSesionRemota
import retrofit2.HttpException
import retrofit2.http.*
import java.io.IOException

data class UsuarioGestion(
    val id: Long, val username: String, val nombre: String?, val rol: String,
    val activo: Boolean, val fechaCreacion: String?, val ultimoAcceso: String?
) {
    val administrable: Boolean get() = rol in setOf("OPERARIO", "SUPERVISOR")
}
data class CrearUsuario(val username: String, val nombre: String, val password: String, val rol: String)
data class ActualizarUsuario(val nombre: String, val rol: String, val activo: Boolean)
data class ResetClave(val password: String)
data class CambioClave(val passwordActual: String, val passwordNueva: String)

interface AdminUsuariosApi {
    @GET("api/v1/usuarios") suspend fun listar(): List<UsuarioGestion>
    @POST("api/v1/usuarios") suspend fun crear(@Body datos: CrearUsuario): UsuarioGestion
    @PUT("api/v1/usuarios/{id}") suspend fun actualizar(@Path("id") id: Long, @Body datos: ActualizarUsuario): UsuarioGestion
    @DELETE("api/v1/usuarios/{id}") suspend fun desactivar(@Path("id") id: Long)
    @PUT("api/v1/usuarios/{id}/password") suspend fun reset(@Path("id") id: Long, @Body datos: ResetClave)
    @PUT("api/v1/usuarios/me/password") suspend fun cambiarMiClave(@Body datos: CambioClave)
}

object ValidacionUsuarios {
    fun username(valor: String) = valor.matches(Regex("[a-z0-9._-]{3,80}"))
    fun nombre(valor: String) = valor.isNotBlank() && valor.length <= 120
    fun clave(valor: String) = valor.isNotBlank() && valor.length >= 12 &&
        valor.toByteArray(Charsets.UTF_8).size <= 72
    fun rol(valor: String) = valor in setOf("OPERARIO", "SUPERVISOR")

    fun errorUsername(valor: String): String? = when {
        valor.isBlank() -> "Ingresa un nombre de usuario."
        valor.length !in 3..80 -> "El usuario debe tener entre 3 y 80 caracteres."
        !username(valor) -> "Usa solo minúsculas, números, punto, guion o guion bajo; sin espacios."
        else -> null
    }

    fun errorNombre(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el nombre completo."
        !nombre(valor.trim()) -> "El nombre debe tener máximo 120 caracteres."
        else -> null
    }

    fun errorClave(valor: String): String? = when {
        valor.isBlank() -> "Ingresa una contraseña."
        valor.length < 12 -> "La contraseña debe tener al menos 12 caracteres."
        !clave(valor) -> "La contraseña supera los 72 bytes UTF-8."
        else -> null
    }

    fun errorConfirmacion(clave: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Repite la contraseña."
        clave != confirmacion -> "Las contraseñas no coinciden."
        else -> null
    }
}

// Captura el JWT de la cuenta actual: una petición antigua nunca utiliza el JWT de otra cuenta.
class UsuariosRepository(private val cuenta: AuthSessionManager.Cuenta) {
    suspend fun <T> ejecutar(admin: Boolean = true, accion: suspend AdminUsuariosApi.() -> T): T {
        check(!admin || cuenta.rol == "ROLE_ADMIN")
        val token = AuthSessionManager.obtenerToken()
        if (token == null || AuthSessionManager.cuentaVigente() != cuenta) throw SinSesionRemota()
        val api = AuthApiClient(BuildConfig.BACKEND_URL, token).crearServicio(AdminUsuariosApi::class.java)
        try {
            val resultado = accion(api)
            if (AuthSessionManager.cuentaVigente() != cuenta) throw SinSesionRemota()
            return resultado
        } catch (e: HttpException) {
            if (e.code() == 401) AuthSessionManager.requiereReautenticacion(cuenta, token)
            throw e
        }
    }
}
fun mensajeUsuarios(e: Exception): String = when (e) {
    is HttpException -> when (e.code()) {
        400 -> "Datos inválidos. Revisa los campos."
        401 -> "Sesión o credenciales inválidas. Inicia sesión nuevamente."
        403 -> "No tienes permiso para esta acción."
        404 -> "Usuario no encontrado."
        409 -> "El nombre de usuario ya existe."
        else -> "El servidor devolvió HTTP ${e.code()}."
    }
    is IOException -> "No se pudo comunicar con el servidor. Comprueba la conexión y actualiza antes de repetir una modificación."
    else -> "No se pudo completar la solicitud."
}
