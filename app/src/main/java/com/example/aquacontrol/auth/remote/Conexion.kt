package com.example.aquacontrol.auth.remote

import java.io.IOException
import retrofit2.HttpException

class SinSesionRemota : IOException("Modo offline: inicia sesión online para sincronizar.")
fun esIndisponibilidad(e: Throwable): Boolean = e is SinSesionRemota ||
    e is java.net.ConnectException || e is java.net.SocketTimeoutException ||
    e is java.net.UnknownHostException || e is java.net.NoRouteToHostException ||
    e is java.net.SocketException || (e is HttpException && e.code() in 500..599)
