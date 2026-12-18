package com.carladumit.entrenasintocar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Texto del estado. Nunca se da solo con el color: el color solo refuerza el texto. */
val Estado.etiqueta: String
    get() = when (this) {
        Estado.LISTO -> "Listo para empezar"
        Estado.MARCHA -> "En marcha"
        Estado.PAUSA -> "En pausa"
    }

/** Color del estado. Son tonos oscuros para que el texto blanco se lea bien encima. */
val Estado.color: Color
    get() = when (this) {
        Estado.LISTO -> Color(0xFF455A64)    // gris azulado
        Estado.MARCHA -> Color(0xFF2E7D32)   // verde
        Estado.PAUSA -> Color(0xFF8D5A00)    // ámbar oscuro
    }

/** Las cámaras del móvil. NINGUNA = la pantalla no usa cámara. */
enum class Camara(val texto: String) { NINGUNA("ninguna"), TRASERA("trasera"), FRONTAL("frontal") }
