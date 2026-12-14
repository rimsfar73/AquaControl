
package com.example.aquacontrol.auth.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente Retrofit para AquaControl Backend.
 *
 * Configura la conexión HTTP y agrega automáticamente
 * el JWT mediante AuthInterceptor.
 */
class AuthApiClient(baseUrl: String, tokenFijo: String? = null) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(tokenFijo))
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    fun <T> crearServicio(interfaz: Class<T>): T {
        return retrofit.create(interfaz)
    }
}
