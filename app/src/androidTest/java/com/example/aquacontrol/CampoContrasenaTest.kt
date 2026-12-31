package com.example.aquacontrol

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.example.aquacontrol.iu.components.CampoContrasena
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CampoContrasenaTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun visibilidadIndependienteYReinicioAlDeshabilitar() {
        val habilitado = mutableStateOf(true)
        val actual = mutableStateOf("ClaveQA-Actual123")
        val nueva = mutableStateOf("ClaveQA-Nueva123")
        compose.setContent {
            MaterialTheme {
                Column {
                    CampoContrasena(actual.value, { actual.value = it }, "Contraseña actual", habilitado.value)
                    CampoContrasena(nueva.value, { nueva.value = it }, "Nueva contraseña", habilitado.value)
                }
            }
        }

        compose.onNodeWithContentDescription("Mostrar Contraseña actual").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Ocultar Contraseña actual").assertIsDisplayed()
        compose.onNodeWithContentDescription("Mostrar Nueva contraseña").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Ocultar Nueva contraseña").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ocultar Contraseña actual").performClick()
        compose.onNodeWithContentDescription("Mostrar Contraseña actual").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ocultar Nueva contraseña").assertIsDisplayed()

        compose.runOnIdle {
            assertEquals("ClaveQA-Actual123", actual.value)
            assertEquals("ClaveQA-Nueva123", nueva.value)
            habilitado.value = false
        }
        compose.onNodeWithContentDescription("Mostrar Nueva contraseña").assertIsDisplayed()
        compose.runOnIdle { habilitado.value = true }
        compose.onNodeWithContentDescription("Mostrar Nueva contraseña").assertIsDisplayed()
        compose.onNodeWithContentDescription("Mostrar Contraseña actual").assertIsDisplayed()
    }
}
