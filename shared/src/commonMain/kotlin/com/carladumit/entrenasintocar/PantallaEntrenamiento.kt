package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun PantallaEntrenamiento(control: ControlEntrenamiento, reconocedor: Reconocedor) {

    var confirmarFin by remember { mutableStateOf(false) }

    // 5 veces por segundo actualiza el tiempo y comprueba el avance automático
    LaunchedEffect(Unit) { while (true) { control.tick(); delay(200) } }

    // Una sola instrucción, la más importante en cada momento (Paso 5 del Tema 6).
    // requisito 4: en pausa o sin encuadre correcto la pantalla dice que NO cuenta
    val instruccion = when {
        control.estado == Estado.LISTO -> "Listo. Di «empezar» o pon los brazos en cruz 2s"
        control.estado == Estado.PAUSA -> "En pausa: no cuento. Brazos en cruz 2 s o «sigue»"
        control.objetivoCumplido -> {
            val sig = control.siguientePaso
            if (sig == null) "¡Último objetivo conseguido! Resumen en ${control.cuentaAtras}s (di «pausa» para frenarlo)"
            else "¡Objetivo conseguido! Ahora: ${sig.ejercicio.nombre} en ${control.cuentaAtras}s (di «pausa» para frenarlo)"
        }
        encuadre(control.postura) != Encuadre.CORRECTO -> "No cuento: colócate para que te vea entero"
        control.abajo -> "Bien, ahora sube"
        else -> "Baja"
    }

    Text("${control.rutina.nombre} (Ejercicio ${control.indice + 1} de ${control.rutina.ejercicios.size})")


    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                "${control.paso.ejercicio.nombre}",
                style = MaterialTheme.typography.headlineMedium
            )

            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.Bottom
            ) {
                Text(
                    "${control.repeticiones}/${control.paso.objetivo}",
                    modifier = Modifier.regionViva(),      // accesibilidad: el contador se anuncia al cambiar
                    style = MaterialTheme.typography.displayLarge
                )

                Text(
                    "⏱ ${formatoTiempo(control.tiempoMs)}",
                    style = MaterialTheme.typography.titleLarge
                )
            }

        }
    }

    // Accesibilidad: el estado se dice con color Y con texto.
    val (colorEstado, textoEstado) = when (control.estado) {
        Estado.LISTO -> Color(0xFF9E9E9E) to "● Listo"
        Estado.MARCHA -> Color(0xFF26A69A) to "● En marcha"
        Estado.PAUSA -> Color(0xFFFF7A3D) to "● En pausa"
    }
    Text(textoEstado, color = colorEstado, style = MaterialTheme.typography.titleLarge)
    Text(instruccion, style = MaterialTheme.typography.titleMedium)

    Spacer(modifier = Modifier.height(12.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(4.dp)) {

            // Cámara con esqueleto + Marcador de encuadre: Cada postura va al control.
            // Una sola cámara frontal da la postura y el gesto de cada imagen.
            CamaraConEsqueleto(control.postura, alDetectarGesto = { control.nuevoGesto(it) }) { control.nuevaPostura(it) }

            Text("Postura de pausa (brazos en cruz, mantenla 2s)")
            LinearProgressIndicator(
                progress = { control.progresoCruz },
                modifier = Modifier.fillMaxWidth()
            )

            // Gestos (Tema 7): ✋ pausa, 👍 siguiente. Componente de Figma «Acción mantenida».
            val estadoGesto = when {
                control.gestoViendo == "None" -> EstadoAccion.INACTIVA
                else -> EstadoAccion.MANTENIENDO
            }
            AccionMantenida(
                estadoGesto,
                if (control.gestoViendo == "None") "Gestos: ✋ pausa · 👍 siguiente" else enCastellano(control.gestoViendo),
                control.progresoGesto,
            )
        }
        Column (modifier = Modifier.weight(1f).padding(4.dp)){

            ControlVoz(control, reconocedor)

            // Botones: cada uno es la fila «Toque» del mapa de órdenes.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                Button(
                    onClick = { control.recibir(Accion.EMPEZAR, Origen.TOQUE) },
                    modifier = Modifier.weight(1f).botonGrande()
                ) {
                    Text(if (control.estado == Estado.LISTO) "Empezar" else "Seguir")
                }

                Button(
                    onClick = { control.recibir(Accion.PAUSA, Origen.TOQUE) },
                    modifier = Modifier.weight(1f).botonGrande()
                ) { Text("Pausa") }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { control.recibir(Accion.SIGUIENTE, Origen.TOQUE) },
                    modifier = Modifier.weight(1f).botonGrande()
                ) { Text("Siguiente") }
                Button(
                    onClick = { confirmarFin = true },
                    modifier = Modifier.weight(1f).botonGrande()
                ) { Text("Terminar") }   // pide confirmación
            }
            Button(
                onClick = { control.sumarRepeticionManual() },
                enabled = control.estado == Estado.MARCHA && !control.objetivoCumplido,
                modifier = Modifier.fillMaxWidth().botonGrande()
            ) { Text("+1 repetición") }

        }
    }

    OutlinedButton(onClick = { control.recibir(Accion.AYUDA, Origen.TOQUE) }, modifier = Modifier.fillMaxWidth().botonGrande()) { Text("Ayuda") }

    OrdenEscrita(control)

    if (confirmarFin) {
        AlertDialog(
            onDismissRequest = { confirmarFin = false },
            title = { Text("¿Terminar el entrenamiento?") },
            text = { Text("Pasarás al resumen.") },
            confirmButton = {
                TextButton(modifier = Modifier.botonGrande(), onClick = { confirmarFin = false; control.recibir(Accion.TERMINAR, Origen.TOQUE) }) { Text("Terminar") }
            },
            dismissButton = { TextButton(modifier = Modifier.botonGrande(), onClick = { confirmarFin = false }) { Text("Seguir entrenando") } },
        )
    }
}
