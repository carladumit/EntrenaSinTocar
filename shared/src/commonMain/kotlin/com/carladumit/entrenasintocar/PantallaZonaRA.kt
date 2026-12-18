package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Consejo para que la cámara frontal vea el cuerpo entero al entrenar sobre la esterilla (Tema 8, Paso 4). */
fun consejo(metros: Float) = when {
    metros < 1.8f -> "Demasiado cerca"
    metros <= 3.2f -> "Distancia buena para entrenar"
    else -> "Demasiado lejos"
}

/** 2.345 → "2,3". Con una cifra decimal basta: la medida tiene un error de varios centímetros. */
fun metrosConComa(d: Float): String {
    val decimas = (d * 10).roundToInt()
    return "${decimas / 10},${decimas % 10}"
}

/** Texto de la instrucción en cada fase (Tema 8, Paso 3). */
fun textoInstruccion(fase: FaseRA, estado: EstadoRA) = when (fase) {
    FaseRA.PROBLEMA -> estado.aviso!!
    FaseRA.BUSCANDO -> comoBuscar
    FaseRA.LISTO -> comoColocar
    FaseRA.COLOCADO -> "Esterilla colocada: muévete, no se mueve"
}

/**
 * Zona RA: coloca la esterilla en el suelo y busca la distancia del móvil (cámara TRASERA).
 * «colocar» / «quitar» llegan igual que el resto de órdenes: por control.recibir(), con su origen.
 */
@Composable
fun PantallaZonaRA(control: ControlEntrenamiento, reconocedor: Reconocedor) {
    // Una sola cámara a la vez: al ir a entrenar primero se QUITA la escena (se apaga la trasera)
    // y se explica el cambio; solo después se enciende la frontal.
    var cambiando by remember { mutableStateOf(false) }

    Text("Zona RA", style = MaterialTheme.typography.headlineMedium)

    if (cambiando) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cambio de cámara", style = MaterialTheme.typography.titleLarge)
                Text("He apagado la cámara trasera, que servía para mirar el suelo.")
                Text("Ahora voy a encender la cámara frontal para verte, contar tus repeticiones y entender tus gestos.")
                Text("Apoya el móvil en el suelo a la distancia que has visto y colócate delante.")
            }
        }
        Button(
            onClick = { control.elegirRutina(control.rutina) },
            modifier = Modifier.fillMaxWidth().botonGrande(),
        ) { Text("Encender la cámara frontal y entrenar") }
        OutlinedButton(onClick = { cambiando = false }, modifier = Modifier.fillMaxWidth().botonGrande()) {
            Text("Volver a la Zona RA")
        }
        return
    }

 0.0
    Text("Esta pantalla usa la cámara trasera. Al entrenar se usará la frontal.")
    Text(compatibilidadRA(), style = MaterialTheme.typography.titleMedium)

    ConPermiso(
        Recurso.CAMARA,
        "La cámara trasera se usa para ver el suelo. Las imágenes se analizan en el dispositivo y no se guardan.",
    ) {
        val estado = control.estadoRA
        val fase = faseRA(estado)
        val d = estado.distanciaM
        // Accesibilidad: la instrucción es región viva (color de fase + texto).
        Column(Modifier.regionViva()) {
            if (fase == FaseRA.COLOCADO && d != null) {
                InstruccionRA(fase, "${metrosConComa(d)} m · ${consejo(d)}")
            } else {
                InstruccionRA(fase, textoInstruccion(fase, estado))
            }
        }

        EscenaRA(
            modifier = Modifier.fillMaxWidth().height(440.dp),
            colocar = control.peticionColocar,
            quitar = control.peticionQuitar,
            alTocar = { x, y -> control.tocarSuelo(x, y) },        // toque en el suelo = orden «colocar» por toque
            alCambiar = { control.nuevoEstadoRA(it) },
        )

        // Botones: la fila «Toque» del mapa de órdenes.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { control.recibir(Accion.COLOCAR, Origen.TOQUE) },
                modifier = Modifier.weight(1f).botonGrande(),
            ) { Text("Colocar") }
            Button(
                onClick = { control.recibir(Accion.QUITAR, Origen.TOQUE) },
                modifier = Modifier.weight(1f).botonGrande(),
            ) { Text("Quitar") }
        }

        ControlVoz(control, reconocedor)
        OrdenEscrita(control)
    }

    Button(onClick = { cambiando = true }, modifier = Modifier.fillMaxWidth().botonGrande()) { Text("Ir a entrenar") }
    OutlinedButton(onClick = { control.volverAlInicio() }, modifier = Modifier.fillMaxWidth().botonGrande()) { Text("Volver al inicio") }
    OutlinedButton(onClick = { control.recibir(Accion.AYUDA, Origen.TOQUE) }, modifier = Modifier.fillMaxWidth().botonGrande()) { Text("Ayuda") }
}
