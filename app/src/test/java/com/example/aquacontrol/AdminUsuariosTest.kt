package com.example.aquacontrol

import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.auth.dto.LoginResponse
import com.example.aquacontrol.iu.admin.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class AdminUsuariosTest {
    private fun cuenta(rol: String) = AuthSessionManager.Cuenta("prueba", rol, "scope", System.currentTimeMillis() + 60000)

    @After fun limpiar() {
        AuthSessionManager.revocarOffline = null
        AuthSessionManager.limpiarSesion()
    }

    @Test fun adminNoPuedeActivarseOffline() {
        try {
            AuthSessionManager.activar(cuenta("ROLE_ADMIN"), null)
            fail("ADMIN requiere JWT")
        } catch (_: IllegalArgumentException) {
            assertNull(AuthSessionManager.cuenta.value)
        }
    }

    @Test fun revocacionCierraSesionYEliminaVerificador() {
        val c = cuenta("ROLE_OPERARIO")
        var revocado: String? = null
        AuthSessionManager.revocarOffline = { revocado = it }
        AuthSessionManager.activar(c, LoginResponse("jwt", "Bearer", 60, c.rol))
        AuthSessionManager.requiereReautenticacion(c, "jwt")
        assertEquals(c.usuario, revocado)
        assertNull(AuthSessionManager.cuenta.value)
        assertNull(AuthSessionManager.obtenerToken())
    }

    @Test fun respuestaDeSesionAntiguaNoCierraSesionNueva() {
        val anterior = cuenta("ROLE_OPERARIO")
        AuthSessionManager.activar(anterior, LoginResponse("jwt-viejo", "Bearer", 60, anterior.rol))
        val nueva = cuenta("ROLE_ADMIN")
        AuthSessionManager.activar(nueva, LoginResponse("jwt-nuevo", "Bearer", 60, nueva.rol))
        AuthSessionManager.requiereReautenticacion(anterior, "jwt-viejo")
        assertEquals(nueva, AuthSessionManager.cuenta.value)
        assertEquals("jwt-nuevo", AuthSessionManager.obtenerToken())
    }

    @Test fun soloRolesOperativosSonAdministrables() {
        assertFalse(UsuarioGestion(1, "admin", null, "ADMIN", true, null, null).administrable)
        assertTrue(UsuarioGestion(2, "operario", null, "OPERARIO", true, null, null).administrable)
        assertTrue(ValidacionUsuarios.rol("SUPERVISOR"))
        assertFalse(ValidacionUsuarios.rol("ADMIN"))
    }

    @Test fun validacionDeNombreYUsername() {
        assertTrue(ValidacionUsuarios.username("operario.01"))
        assertFalse(ValidacionUsuarios.username("Operario 01"))
        assertFalse(ValidacionUsuarios.username("ab"))
        assertFalse(ValidacionUsuarios.nombre(" "))
        assertFalse(ValidacionUsuarios.nombre("a".repeat(121)))
    }

    @Test fun limitePasswordPorBytesUtf8() {
        assertFalse(ValidacionUsuarios.clave("12345678901"))
        assertTrue(ValidacionUsuarios.clave("123456789012"))
        assertTrue(ValidacionUsuarios.clave("á".repeat(36)))
        assertFalse(ValidacionUsuarios.clave("á".repeat(37)))
    }
    @Test fun mensajesDeValidacionDeUsuario() {
        assertNotNull(ValidacionUsuarios.errorUsername(" "))
        assertNotNull(ValidacionUsuarios.errorUsername("ab"))
        assertNotNull(ValidacionUsuarios.errorUsername("Operario 01"))
        assertNull(ValidacionUsuarios.errorUsername("operario.01"))
        assertNotNull(ValidacionUsuarios.errorNombre(" "))
        assertNotNull(ValidacionUsuarios.errorNombre("a".repeat(121)))
        assertNull(ValidacionUsuarios.errorNombre("Trabajador QA"))
    }

    @Test fun mensajesDeValidacionDeClaveYConfirmacion() {
        val clave = "123456789012"
        assertNotNull(ValidacionUsuarios.errorClave(""))
        assertNotNull(ValidacionUsuarios.errorClave("12345678901"))
        assertNotNull(ValidacionUsuarios.errorClave("á".repeat(37)))
        assertNull(ValidacionUsuarios.errorClave(clave))
        assertNull(ValidacionUsuarios.errorClave("á".repeat(36)))
        assertNotNull(ValidacionUsuarios.errorConfirmacion(clave, ""))
        assertEquals("Las contraseñas no coinciden.",
            ValidacionUsuarios.errorConfirmacion(clave, clave + "1"))
        assertNull(ValidacionUsuarios.errorConfirmacion(clave, clave))
    }
    @Test fun gestionSoloConServidorDisponibleYSinOperacionActiva() {
        assertFalse(AdminUsuariosEstado().puedeModificar)
        assertFalse(AdminUsuariosEstado(sinServidor = true).puedeModificar)
        assertFalse(AdminUsuariosEstado(disponible = true, ocupado = true).puedeModificar)
        assertTrue(AdminUsuariosEstado(disponible = true).puedeModificar)
    }
}
