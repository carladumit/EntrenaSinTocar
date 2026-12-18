package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaResumen(control: ControlEntrenamiento, reconocedor: Reconocedor) {

    Text("Resumen de la rutina", style = MaterialTheme.typography.headlineMedium)

    Text("Repeticiones por ejercicio", style = MaterialTheme.typography.titleLarge)
    control.resultados.forEach { Text("• ${it.ejercicio.nombre}: ${it.hechas} de ${it.objetivo}") }

    Text("Tiempo: ${formatoTiempo(control.tiempoMs)}", style = MaterialTheme.typography.titleLarge)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text("Últimas órdenes", style = MaterialTheme.typography.titleLarge)

            if (control.ultimasOrdenes.isEmpty()) Text("Ninguna")
            control.ultimasOrdenes.takeLast(6).reversed()
                .forEach { Text("• ${it.accion.texto} (por ${it.origen.texto})") }
        }
    }

    Button(onClick = { control.recibir(Accion.FAVORITO, Origen.TOQUE) }, modifier = Modifier.fillMaxWidth().botonGrande()) {
        Text(if (control.favorito) "Quitar de favoritos" else "Guardar en favoritos")
    }
    Text(if (control.favorito) "⭐ Guardada como favorita" else "No guardada como favorita", style = MaterialTheme.typography.titleMedium)

    // Favorito con una sonrisa (Tema 7, Paso 4): cámara frontal + «Acción mantenida».
    val estadoSonrisa = when {
        control.progresoSonrisa > 0f -> EstadoAccion.MANTENIENDO
        control.favorito -> EstadoAccion.HECHA
        else -> EstadoAccion.INACTIVA
    }
    AccionMantenida(
        estadoSonrisa,
        when (estadoSonrisa) {
            EstadoAccion.HECHA -> "⭐ Favorita guardada"
            EstadoAccion.MANTENIENDO -> "Sigue sonriendo…"
            EstadoAccion.INACTIVA -> "Sonríe 0,8 segundos para guardar como favorito"
        },
        control.progresoSonrisa,
    )
    FuenteCara { control.nuevaCara(it) }

    ControlVoz(control, reconocedor)
    OrdenEscrita(control)

    OutlinedButton(onClick = { control.volverAlInicio() }, modifier = Modifier.fillMaxWidth().botonGrande()) { Text("Volver al inicio") }
}
