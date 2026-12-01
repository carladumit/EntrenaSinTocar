package com.carladumit.entrenasintocar

import androidx.compose.runtime.Composable

/** Los tres momentos del micrófono. La pantalla los enseña para que el usuario sepa si le están oyendo. */
enum class EstadoVoz { PARADO, ESCUCHANDO, HABLANDO, PROCESANDO }

/**
 * Convierte voz en texto. Cada plataforma lo hace a su manera:
 *   Android    → el reconocedor de voz del móvil (SpeechRecognizer).
 *   Escritorio → Vosk, un reconocedor que funciona sin Internet.
 * La pantalla solo usa esto; no sabe en qué plataforma está.
 */
interface Reconocedor {
    val estado: EstadoVoz
    val error: String?
    /**
     * Escucha UNA frase. Al terminar llama a [alTerminar] con TODAS las alternativas que ha entendido,
     * de la más a la menos probable (lista vacía si no ha oído nada).
     */
    fun escuchar(alTerminar: (frases: List<String>) -> Unit)
}

/** Convierte texto en voz */
interface Hablante {
    fun decir(texto: String)
}

/** Cada plataforma da su propio Reconocedor (ficheros Voz.android.kt y Voz.jvm.kt). */
@Composable
expect fun rememberReconocedor(): Reconocedor

@Composable
expect fun rememberHablante(): Hablante
