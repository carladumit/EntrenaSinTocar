package com.carladumit.entrenasintocar

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "EntrenaSinTocar",
        state = rememberWindowState(width = 520.dp, height = 950.dp),
    ) {
        App()
    }
}
