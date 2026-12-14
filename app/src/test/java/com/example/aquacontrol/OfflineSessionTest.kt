package com.example.aquacontrol

import com.example.aquacontrol.auth.AuthSessionManager
import com.example.aquacontrol.auth.OfflineCredentials
import com.example.aquacontrol.auth.remote.esIndisponibilidad
import org.junit.Test
import org.junit.Assert.*

class OfflineSessionTest {
    @Test fun offlineNoInventaJwtYSeparaCuentas() {
        val uno = OfflineCredentials.scope("http://servidor:8080/","operario")
        assertEquals(uno,OfflineCredentials.scope("http://servidor:8080","operario"))
        assertNotEquals(uno,OfflineCredentials.scope("http://servidor:8080","supervisor"))
        assertNotEquals(uno,OfflineCredentials.scope("http://otro:8080","operario"))
        val c=AuthSessionManager.Cuenta("operario","ROLE_OPERARIO",uno,System.currentTimeMillis()+60000)
        try {
            AuthSessionManager.activar(c,null)
            assertNull(AuthSessionManager.obtenerToken())
            assertEquals(c,AuthSessionManager.cuentaVigente())
            assertTrue(AuthSessionManager.sinConexion.value)
        } finally { AuthSessionManager.limpiarSesion() }
    }
    @Test fun soloFallosDeConexionHabilitanFallback() {
        assertTrue(esIndisponibilidad(java.net.ConnectException()))
        assertFalse(esIndisponibilidad(javax.net.ssl.SSLHandshakeException("certificado")))
        assertFalse(esIndisponibilidad(IllegalStateException("credenciales rechazadas")))
    }
}
