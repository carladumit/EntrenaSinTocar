package com.carladumit.entrenasintocar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * El componente «IndicadorMicro» de Figma: un punto de color y un texto.
 *   Parado     → gris   «Pulsa el botón y habla»
 *   Escuchando → rojo   «Te escucho…»
 *   Procesando → ámbar  «Pensando…»
 * Si hay error, debajo aparece el motivo en rojo.
 */
@Composable
fun IndicadorMicro(estado: EstadoVoz, error: String?) {
    val (color, texto) = when (estado) {
        EstadoVoz.PARADO -> Color(0xFF9E9E9E) to "Pulsa el botón y habla"
        EstadoVoz.ESCUCHANDO -> Color(0xFFD32F2F) to "Te escucho…"
        EstadoVoz.PROCESANDO -> Color(0xFFFFA000) to "Pensando…"
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Accesibilidad: región viva, el lector de pantalla anuncia cada cambio (color + texto).
        Row(Modifier.regionViva(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(16.dp).background(color, CircleShape))
            Text(texto, style = MaterialTheme.typography.titleMedium)
        }
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
    }
}
