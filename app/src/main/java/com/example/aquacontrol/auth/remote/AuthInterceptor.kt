package com.example.aquacontrol.auth.remote

import com.example.aquacontrol.auth.AuthSessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenFijo: String? = null) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val login = original.url().encodedPath().endsWith("/auth/login")
        val cuenta = AuthSessionManager.cuenta.value
        val token = tokenFijo ?: AuthSessionManager.obtenerToken()
        if (!login && cuenta != null && (token.isNullOrBlank() || AuthSessionManager.cuentaVigente() == null)) throw SinSesionRemota()
        val request = original.newBuilder().apply {
            if (!login && !token.isNullOrBlank()) header("Authorization", "Bearer $token")
        }.build()
        return try {
            chain.proceed(request).also { respuesta ->
                if (!login && tokenFijo == null && AuthSessionManager.cuenta.value == cuenta) {
                    AuthSessionManager.informarConexion(respuesta.code() < 500)
                    if (respuesta.code() == 401) AuthSessionManager.requiereReautenticacion(cuenta,token)
                }
            }
        } catch (e: java.io.IOException) {
            if (tokenFijo == null && AuthSessionManager.cuenta.value == cuenta && esIndisponibilidad(e)) AuthSessionManager.informarConexion(false)
            throw e
        }
    }
}
