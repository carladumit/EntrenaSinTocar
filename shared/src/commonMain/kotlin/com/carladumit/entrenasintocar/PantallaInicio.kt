package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
fun PantallaInicio(control: ControlEntrenamiento) {

        Text("EntrenaSinTocar", style = MaterialTheme.typography.headlineMedium)

        // si falta el permiso muestra la Tarjeta de permiso. si está, muestra el contenido.
        ConPermiso(
            Recurso.CAMARA,
            "La cámara se usa para verte y contar tus repeticiones. Las imágenes se analizan en el dispositivo y no se guardan."
        ) {
            ConPermiso(
                Recurso.MICROFONO,
                "El micrófono se usa para obedecer tus órdenes habladas."
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Text("Elige tu rutina", style = MaterialTheme.typography.titleLarge)

                RUTINAS.forEach { r ->

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Text("${r.nombre}: ${r.descripcion}")

                            if (r == control.rutina) {
                                Button(onClick = { control.elegirRutina(r) }) { Text(r.nombre) }
                            } else {
                                OutlinedButton(onClick = { control.elegirRutina(r) }) { Text(r.nombre) }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
    }
}