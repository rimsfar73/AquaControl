package com.example.aquacontrol.data.offline

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.data.AppDatabase
import kotlinx.coroutines.launch

@Composable
fun OfflinePanel(db: AppDatabase, cuenta: AuthSessionManager.Cuenta, cerrarSesion: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val desconectado by AuthSessionManager.sinConexion.collectAsState()
    val estadoCatalogo by OfflineRuntime.estadoCatalogo.collectAsState()
    val operaciones by remember(db) { db.offlineDao().observarPendientes() }.collectAsState(initial=emptyList())
    var mostrar by remember { mutableStateOf(false) }
    var cambiarClave by remember { mutableStateOf(false) }
    var tokenValido by remember { mutableStateOf(AuthSessionManager.obtenerToken() != null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(cuenta) { while(true) { tokenValido = AuthSessionManager.obtenerToken() != null; kotlinx.coroutines.delay(1000) } }
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal=8.dp)) {
        estadoCatalogo?.let { Text(it,style=MaterialTheme.typography.bodySmall) }
        if (desconectado || !tokenValido) Text("Modo offline · ${if(!tokenValido) "Reingresa online para sincronizar" else "Servidor no disponible"}",color=MaterialTheme.colorScheme.error)
        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            if (tokenValido && !desconectado) TextButton(onClick={cambiarClave=true}) { Text("Mi clave") }
            if (operaciones.isNotEmpty()) TextButton(onClick={mostrar=true}) { Text("Pendientes (${operaciones.size})") }
            if (!tokenValido) TextButton(onClick=cerrarSesion) { Text("Reconectar / iniciar sesión") }
            else if (operaciones.isNotEmpty() || desconectado) TextButton(onClick={SyncWorker.programar(context,cuenta.scope)}) { Text("Sincronizar") }
        }
    }
    if (tokenValido && !desconectado) {
        // El usuario solo puede cambiar su propia contraseña.
        if (cambiarClave) com.example.aquacontrol.iu.admin.CambiarMiClaveDialog(cuenta) { cambiarClave = false }
    } else if (cambiarClave) {
        LaunchedEffect(Unit) { cambiarClave = false }
    }
    if (mostrar) AlertDialog(onDismissRequest={mostrar=false},title={Text("Registros locales pendientes")},text={
        Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState())) {
            if(operaciones.isEmpty()) Text("Sin pendientes.")
            operaciones.forEach { op ->
                Text("${op.tipo} · Línea ${op.lineaId} · ${op.estado}")
                val dato = runCatching { com.google.gson.JsonParser.parseString(op.json).asJsonObject }.getOrNull()
                val detalle = if(op.tipo=="TEMPERATURA") dato?.get("temperatura")?.toString()?.plus(" °C") else dato?.get("duracionSegundos")?.toString()?.plus(" segundos")
                Text("${dato?.get("fechaHora")?.asString.orEmpty()} · ${detalle.orEmpty()}")
                if(op.foto!=null) Text("Evidencia conservada localmente")
                op.motivo?.let { Text(it,color=MaterialTheme.colorScheme.error) }
                HorizontalDivider()
            }
        }
    },confirmButton={TextButton(onClick={mostrar=false}){Text("Cerrar")}},dismissButton={
        if(tokenValido && operaciones.any{it.estado=="BLOCKED"}) TextButton(onClick={scope.launch{db.offlineDao().reintentarBloqueados();SyncWorker.programar(context,cuenta.scope)}}){Text("Reintentar bloqueados")}
    })
}
