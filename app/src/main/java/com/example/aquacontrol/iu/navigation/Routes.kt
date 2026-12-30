// Centraliza los nombres de rutas y sus parámetros para la navegación.
package com.example.aquacontrol.iu.navigation

object Routes {
    // Loggin
    const val LOGIN = "login"

    // Roles
    const val ROLE_SELECTION = "roleSelection"
    const val OPERARIO_HOME = "operarioHome"
    const val SUPERVISOR_HOME = "supervisorHome"
    const val ADMIN_HOME = "adminHome"

    // Granjas
    const val GRANJAS = "granjas"

    // Galpones
    const val GALPONES = "galpones"
    const val GALPONES_PARAM = "galpones/{granjaId}"

    // Líneas
    const val LINEAS = "lineas"
    const val LINEAS_PARAM = "lineas/{galponId}"

    // Detalle de línea
    const val DETALLE_LINEA = "detalleLinea"
    const val DETALLE_LINEA_PARAM = "detalleLinea/{lineaId}"

    // Registro manual de temperaturas
    const val REGISTRAR_TEMPERATURA = "registrarTemperatura"
    const val REGISTRAR_TEMPERATURA_PARAM =
        "$REGISTRAR_TEMPERATURA/{lineaId}"

    // Historial de temperaturas
    const val HISTORIAL_TEMPERATURAS = "historialTemperaturas"
    const val HISTORIAL_TEMPERATURAS_PARAM =
        "$HISTORIAL_TEMPERATURAS/{lineaId}"

    // Identifica una medición del historial por su línea y su ID.
    // AppNavHost conectará esta ruta con DetalleTemperaturaScreen.
    const val DETALLE_TEMPERATURA = "detalleTemperatura"
    const val DETALLE_TEMPERATURA_PARAM =
        "$DETALLE_TEMPERATURA/{lineaId}/{medicionId}"

    // Alertas
    const val ALERTAS = "alertas"

    // Flushing
    const val FLUSHING = "flushing"
    const val FLUSHING_PARAM = "flushing/{lineaId}"
    const val REGISTRAR_FLUSHING = "registrarFlushing"

    // Detalle de un registro de flushing
    const val DETALLE_FLUSHING = "flushingDetalle"
    const val DETALLE_FLUSHING_PARAM =
        "$DETALLE_FLUSHING/{lineaId}/{eventoId}"

    // Simulación de temperaturas
    const val SIMULACION = "simulacion"
}