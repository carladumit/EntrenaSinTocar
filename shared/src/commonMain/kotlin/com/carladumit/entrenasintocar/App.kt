package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    val reconocedor = rememberReconocedor()
    val hablante = rememberHablante()
    val control = remember { ControlEntrenamiento(hablar = { hablante.decir(it) }) }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (control.pantalla) {
                    Pantalla.INICIO -> PantallaInicio(control)
                    Pantalla.ZONA_RA -> PantallaZonaRA(control, reconocedor)
                    Pantalla.ENTRENAMIENTO -> PantallaEntrenamiento(control, reconocedor)
                    Pantalla.RESUMEN -> PantallaResumen(control, reconocedor)
                }
                if (control.ayudaVisible) {
                    Card(Modifier.fillMaxWidth()) { Text(TEXTO_AYUDA, Modifier.padding(16.dp)) }
                }
            }
        }
    }
}


// =========================================================================================
// PIEZAS COMUNES
// =========================================================================================

/**
 * El «Indicador de voz» (IndicadorMicro del Tema 5) + el botón 🎤 + lo último que se oyó.
 * Igual que el Paso 4 del Tema 5, pero lo que se oye va a control.alOirVoz() en vez de a una lista de la compra.
 * Se desactiva mientras escucha para no pulsarlo dos veces.
 */
@Composable
fun ControlVoz(control: ControlEntrenamiento, reconocedor: Reconocedor) {

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            IndicadorMicro(reconocedor.estado, reconocedor.error)

            Button(
                onClick = { reconocedor.escuchar { control.alOirVoz(it) } },
                enabled = reconocedor.estado == EstadoVoz.PARADO,
                modifier = Modifier.fillMaxWidth().botonGrande(),
            ) { Text("Usar control por voz") }

            if (control.ultimaFrase.isNotEmpty()) Text("Has dicho: ${control.ultimaFrase}")
            if (control.mensaje.isNotEmpty()) Text(
                control.mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/** Ayuda: escribir la orden como si se hubiera dicho */
@Composable
fun OrdenEscrita(control: ControlEntrenamiento) {

    var texto by remember { mutableStateOf("") }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ){

        OutlinedTextField(
            value = texto, onValueChange = { texto = it }, singleLine = true,
            label = { Text("Orden escrita (pruebas)") }, modifier = Modifier.weight(1f),
        )

        Button(onClick = { control.alOirVoz(listOf(texto)); texto = "" }, modifier = Modifier.botonGrande()) { Text("Enviar") }
    }
}

fun formatoTiempo(ms: Long): String {
    val s = ms / 1000
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}
