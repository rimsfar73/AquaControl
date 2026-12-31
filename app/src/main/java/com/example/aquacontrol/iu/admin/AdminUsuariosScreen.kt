package com.example.aquacontrol.iu.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.iu.components.CampoContrasena
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@Composable
fun AdminUsuariosScreen(cuenta: AuthSessionManager.Cuenta) {
    val vm: AdminUsuariosViewModel = viewModel(factory = viewModelFactory {
        initializer { AdminUsuariosViewModel(cuenta) }
    })
    val estado by vm.estado.collectAsState()
    var buscar by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var alta by remember { mutableStateOf(false) }
    var editar by remember { mutableStateOf<UsuarioGestion?>(null) }
    var desactivar by remember { mutableStateOf<UsuarioGestion?>(null) }
    var reset by remember { mutableStateOf<UsuarioGestion?>(null) }
    var miClave by remember { mutableStateOf(false) }
    LaunchedEffect(cuenta) {
        vm.cargar()
        while (true) {
            delay(5_000)
            vm.comprobarConexion()
        }
    }
    LaunchedEffect(estado.disponible) {
        if (!estado.disponible) {
            alta = false
            editar = null
            desactivar = null
            reset = null
            miClave = false
        }
    }

    Scaffold(
        topBar = {
            Surface(color = Color(0xFF082C42), contentColor = Color.White) {
                Column(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp)) {
                    Text("AquaControl", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Administración Ariztía · ${cuenta.usuario}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { miClave = true }, enabled = estado.puedeModificar) {
                            Text("Mi contraseña", color = Color.White.copy(alpha = if (estado.puedeModificar) 1f else 0.45f))
                        }
                        TextButton(onClick = { AuthSessionManager.limpiarSesion() }) {
                            Text("Cerrar sesión", color = Color.White)
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Gestión de usuarios", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Requiere conexión con el servidor. Las cuentas desactivadas se conservan.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { alta = true }, enabled = estado.puedeModificar) { Text("Nuevo usuario") }
                    OutlinedButton(onClick = vm::cargar, enabled = !estado.ocupado) { Text("Actualizar") }
                }
                if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (estado.sinServidor) {
                    Text("Servidor no disponible", color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold)
                    Text("La gestión de usuarios requiere conexión con el servidor.",
                        color = MaterialTheme.colorScheme.error)
                }
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                estado.aviso?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            }
            if (estado.disponible) {
                item {
                    val activos = estado.usuarios.count { it.activo }
                    Text("${estado.usuarios.size} cuentas · $activos activas · ${estado.usuarios.size - activos} inactivas",
                        style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(buscar, { buscar = it }, label = { Text("Buscar nombre o usuario") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Todos", "Activos", "Inactivos").forEach { opcion ->
                            FilterChip(selected = filtro == opcion, onClick = { filtro = opcion }, label = { Text(opcion) })
                        }
                    }
                }
                val visibles = estado.usuarios.filter {
                    (it.username.contains(buscar, true) || it.nombre.orEmpty().contains(buscar, true)) &&
                        (filtro == "Todos" || (filtro == "Activos" && it.activo) || (filtro == "Inactivos" && !it.activo))
                }
                if (visibles.isEmpty()) item { Text("No hay usuarios que coincidan.") }
                items(visibles, key = { it.id }) { usuario ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(usuario.nombre ?: usuario.username, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("@${usuario.username} · ${usuario.rol}")
                            Text(if (usuario.activo) "Activo" else "Inactivo",
                                color = if (usuario.activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            Text("Creación (UTC): ${usuario.fechaCreacion ?: "Sin registro"}", style = MaterialTheme.typography.bodySmall)
                            Text("Último acceso (UTC): ${usuario.ultimoAcceso ?: "Sin registro"}", style = MaterialTheme.typography.bodySmall)
                            if (usuario.administrable) {
                                Row {
                                    TextButton(onClick = { editar = usuario }, enabled = estado.puedeModificar) { Text("Editar") }
                                    TextButton(onClick = { reset = usuario }, enabled = estado.puedeModificar) { Text("Clave") }
                                }
                                if (usuario.activo) OutlinedButton(onClick = { desactivar = usuario }, enabled = estado.puedeModificar) { Text("Desactivar") }
                                else Text("Para reactivar, edita el usuario y marca Activo.", style = MaterialTheme.typography.bodySmall)
                            } else Text("Cuenta protegida", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
    if (estado.disponible && alta) UsuarioDialog(null, { alta = false }) { username, nombre, rol, _, clave ->
        alta = false
        vm.crear(CrearUsuario(username, nombre, clave, rol))
    }
    editar?.takeIf { estado.disponible }?.let { usuario ->
        UsuarioDialog(usuario, { editar = null }) { _, nombre, rol, activo, _ ->
            editar = null
            vm.actualizar(usuario.id, ActualizarUsuario(nombre, rol, activo))
        }
    }
    desactivar?.takeIf { estado.disponible }?.let { usuario ->
        AlertDialog(onDismissRequest = { desactivar = null }, title = { Text("Desactivar usuario") },
            text = { Text("¿Desactivar @${usuario.username}? Perderá el acceso al servidor. No se eliminará su historial.") },
            confirmButton = { TextButton(onClick = { desactivar = null; vm.desactivar(usuario.id) }) { Text("Desactivar") } },
            dismissButton = { TextButton(onClick = { desactivar = null }) { Text("Cancelar") } })
    }
    reset?.takeIf { estado.disponible }?.let { usuario ->
        ClaveDialog("Restablecer clave de @${usuario.username}", false, { reset = null }) { _, nueva ->
            reset = null
            vm.reset(usuario.id, nueva)
        }
    }
    if (estado.disponible && miClave) CambiarMiClaveDialog(cuenta) { miClave = false }
}

@Composable
private fun UsuarioDialog(usuario: UsuarioGestion?, cerrar: () -> Unit,
                          guardar: (String, String, String, Boolean, String) -> Unit) {
    var username by remember { mutableStateOf(usuario?.username.orEmpty()) }
    var nombre by remember { mutableStateOf(usuario?.nombre.orEmpty()) }
    var rol by remember { mutableStateOf(usuario?.rol ?: "OPERARIO") }
    var activo by remember { mutableStateOf(usuario?.activo ?: true) }
    var clave by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    val alta = usuario == null
    val errorUsuario = ValidacionUsuarios.errorUsername(username)
    val errorNombre = ValidacionUsuarios.errorNombre(nombre)
    val errorClave = ValidacionUsuarios.errorClave(clave)
    val errorConfirmar = ValidacionUsuarios.errorConfirmacion(clave, confirmar)
    val valido = errorUsuario == null && errorNombre == null && ValidacionUsuarios.rol(rol) &&
        (!alta || (errorClave == null && errorConfirmar == null))
    AlertDialog(onDismissRequest = cerrar,
        title = { Text(if (alta) "Crear usuario" else "Editar usuario") },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(username, { username = it }, label = { Text("Usuario") },
                    enabled = alta, singleLine = true, isError = errorUsuario != null && username.isNotEmpty(),
                    supportingText = if (alta || errorUsuario != null) {
                        { Text(errorUsuario ?: "3–80 caracteres: minúsculas, números, punto, guion o guion bajo.") }
                    } else null,
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre completo") }, singleLine = true,
                    isError = errorNombre != null && nombre.isNotEmpty(),
                    supportingText = if (errorNombre != null) { { Text(errorNombre) } } else null,
                    modifier = Modifier.fillMaxWidth())
                Text("Rol")
                listOf("OPERARIO", "SUPERVISOR").forEach { opcion ->
                    Row {
                        RadioButton(selected = rol == opcion, onClick = { rol = opcion })
                        Text(opcion, Modifier.padding(top = 12.dp))
                    }
                }
                if (alta) {
                    CampoClave(clave, { clave = it }, "Contraseña inicial",
                        error = errorClave, ayuda = "Mínimo 12 caracteres y máximo 72 bytes UTF-8.")
                    CampoClave(confirmar, { confirmar = it }, "Confirmar contraseña", error = errorConfirmar)
                } else {
                    Row { Checkbox(checked = activo, onCheckedChange = { activo = it }); Text("Activo", Modifier.padding(top = 12.dp)) }
                    Text("Cambiar rol o estado invalida la sesión anterior.")
                }
            }
        },
        confirmButton = { TextButton(onClick = { guardar(username, nombre.trim(), rol, activo, clave) }, enabled = valido) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } })
}

@Composable
private fun CampoClave(valor: String, cambiar: (String) -> Unit, etiqueta: String,
                       habilitado: Boolean = true, error: String? = null, ayuda: String? = null) {
    val mensaje = error ?: ayuda
    CampoContrasena(valor, cambiar, etiqueta, habilitado,
        isError = error != null && valor.isNotEmpty(),
        supportingText = if (mensaje != null) { { Text(mensaje) } } else null,
        modifier = Modifier.fillMaxWidth())
}

@Composable
private fun ClaveDialog(titulo: String, propia: Boolean, cerrar: () -> Unit,
                        ocupado: Boolean = false, error: String? = null,
                        guardar: (String, String) -> Unit) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    val errorNueva = ValidacionUsuarios.errorClave(nueva)
    val errorConfirmacion = ValidacionUsuarios.errorConfirmacion(nueva, confirmacion)
    AlertDialog(onDismissRequest = { if (!ocupado) cerrar() }, title = { Text(titulo) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (propia) CampoClave(actual, { actual = it }, "Contraseña actual", !ocupado,
                    error = if (actual.isBlank()) "Ingresa tu contraseña actual." else null)
                CampoClave(nueva, { nueva = it }, "Nueva contraseña", !ocupado,
                    error = errorNueva, ayuda = "Mínimo 12 caracteres y máximo 72 bytes UTF-8.")
                CampoClave(confirmacion, { confirmacion = it }, "Confirmar contraseña", !ocupado, error = errorConfirmacion)
                Text("Se invalidará la sesión anterior.")
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { guardar(actual, nueva) },
                enabled = !ocupado && (!propia || actual.isNotBlank()) && errorNueva == null && errorConfirmacion == null) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = cerrar, enabled = !ocupado) { Text("Cancelar") } })
}

@Composable
fun CambiarMiClaveDialog(cuenta: AuthSessionManager.Cuenta, cerrar: () -> Unit) {
    val scope = rememberCoroutineScope()
    var ocupado by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    ClaveDialog("Cambiar mi contraseña", true, cerrar, ocupado, error) { actual, nueva ->
        if (!ocupado) {
            ocupado = true
            error = null
            val token = AuthSessionManager.obtenerToken()
            scope.launch {
                try {
                    UsuariosRepository(cuenta).ejecutar(admin = false) {
                        cambiarMiClave(CambioClave(actual, nueva))
                    }
                    AuthSessionManager.requiereReautenticacion(cuenta, token)
                    cerrar()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = mensajeUsuarios(e) }
                finally { ocupado = false }
            }
        }
    }
}
