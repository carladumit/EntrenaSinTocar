package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun TarjetaEjercicio(titulo: String, texto: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge)
            Text(texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PantallaBienvenida(control: ControlEntrenamiento) {
    Text("Entrena sin tocar", style = MaterialTheme.typography.headlineMedium)
    Text("Dos ejercicios, contados por la cámara", style = MaterialTheme.typography.bodyLarge)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TarjetaEjercicio(
            titulo = "Sentadillas",
            texto = "Baja hasta que la rodilla quede en ángulo recto",
            modifier = Modifier.weight(1f),
        )
        TarjetaEjercicio(
            titulo = "Zancadas",
            texto = "Un paso adelante y baja la rodilla hacia atrás",
            modifier = Modifier.weight(1f),
        )
    }

    Spacer(Modifier.height(300.dp))

    Button(
        onClick = { control.marcarRutina(RUTINA_SUAVE) },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("Soy principiante") }

    OutlinedButton(
        onClick = { control.marcarRutina(RUTINA_INTENSA) },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("Ya entreno") }
}