package com.carladumit.entrenasintocar

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Accesibilidad: todos los botones miden al menos 56 dp. Se añade al modifier de cada botón. */
fun Modifier.botonGrande(): Modifier = padding(4.dp).heightIn(min = 56.dp).widthIn(min = 56.dp)

/** Accesibilidad: el lector de pantalla anuncia cada cambio de este elemento (indicador de voz, contador). */
fun Modifier.regionViva(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }
