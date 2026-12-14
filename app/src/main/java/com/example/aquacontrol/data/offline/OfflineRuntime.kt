package com.example.aquacontrol.data.offline

import android.content.Context
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.data.AppDatabase

object OfflineRuntime {
    private lateinit var context: Context
    val estadoCatalogo = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    fun init(context: Context) { this.context = context.applicationContext }
    fun database(cuenta: AuthSessionManager.Cuenta): AppDatabase = AppDatabase.getInstance(context, cuenta.scope)
}
