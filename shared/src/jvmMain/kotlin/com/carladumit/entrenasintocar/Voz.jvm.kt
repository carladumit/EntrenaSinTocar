package com.carladumit.entrenasintocar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.vosk.LibVosk
import org.vosk.LogLevel
import org.vosk.Model
import org.vosk.Recognizer
import java.io.File
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.swing.SwingUtilities
import kotlin.concurrent.thread

/** Dónde deja Gradle el modelo de español de Vosk (lo descarga la primera vez que compilas desktopApp). */
private val CARPETA_MODELO = File(System.getProperty("user.home"), ".vosk/vosk-model-small-es-0.42")

/** El modelo tarda un par de segundos en cargarse: se carga una sola vez. */
private val modelo: Model by lazy {
    LibVosk.setLogLevel(LogLevel.WARNINGS)
    Model(CARPETA_MODELO.path)
}

/**
 * Vosk devuelve JSON como {"text" : "añade pan"}; con alternativas activadas, una lista de ellas.
 * CAMBIO: se sacan TODOS los textos (findAll), no solo el primero.
 */
private fun textosDe(json: String): List<String> =
    Regex("\"text\"\\s*:\\s*\"([^\"]*)\"").findAll(json).map { it.groupValues[1] }.filter { it.isNotEmpty() }.toList()

/** Reconocedor de escritorio: Vosk + el micrófono del ordenador. No necesita Internet. */
private class ReconocedorEscritorio : Reconocedor {
    override var estado by mutableStateOf(EstadoVoz.PARADO)
    override var error by mutableStateOf<String?>(null)
    @Volatile var seguir = true   // false al salir de la pantalla: el hilo se para

    override fun escuchar(alTerminar: (List<String>) -> Unit) {
        error = null
        if (!CARPETA_MODELO.exists()) {
            error = "Falta el modelo de voz en ${CARPETA_MODELO.path}. Compila desktopApp con Internet una vez."
            return
        }
        estado = EstadoVoz.ESCUCHANDO
        // El micrófono se lee en otro hilo para que la ventana no se congele.
        thread(isDaemon = true) {
            var frases = emptyList<String>()
            try {
                val formato = AudioFormat(16000f, 16, 1, true, false)   // 16 kHz, mono: lo que pide Vosk
                val micro = AudioSystem.getTargetDataLine(formato).apply { open(formato); start() }
                Recognizer(modelo, 16000f).use { rec ->
                    rec.setMaxAlternatives(3)                               // NUEVO: hasta 3 alternativas
                    val trozo = ByteArray(4096)
                    val limite = System.currentTimeMillis() + 8000          // como mucho 8 segundos
                    while (seguir && System.currentTimeMillis() < limite) {
                        val n = micro.read(trozo, 0, trozo.size)
                        if (rec.acceptWaveForm(trozo, n)) {                 // true = ha detectado un silencio
                            frases = textosDe(rec.result)
                            if (frases.isNotEmpty()) break                  // había frase antes del silencio: listo
                        }
                    }
                    if (frases.isEmpty()) frases = textosDe(rec.finalResult)   // lo que haya oído hasta el límite
                }
                micro.stop(); micro.close()
            } catch (e: Exception) {
                // Sin micrófono, o lo está usando otra aplicación.
                SwingUtilities.invokeLater { estado = EstadoVoz.PARADO; error = "No puedo usar el micrófono: ${e.message}" }
                return@thread
            }
            // Volver al hilo de la ventana para tocar el estado de la pantalla.
            SwingUtilities.invokeLater {
                estado = EstadoVoz.PARADO
                if (seguir) alTerminar(frases)
            }
        }
    }
}

@Composable
actual fun rememberReconocedor(): Reconocedor {
    val r = remember { ReconocedorEscritorio() }
    DisposableEffect(Unit) { onDispose { r.seguir = false } }
    return r
}

/** La app habla con la voz del sistema operativo. */
@Composable
actual fun rememberHablante(): Hablante = remember {
    object : Hablante {
        override fun decir(texto: String) {
            val so = System.getProperty("os.name").lowercase()
            val orden = when {
                so.contains("win") -> listOf(
                    "powershell", "-Command",
                    "Add-Type -AssemblyName System.Speech; " +
                        "(New-Object System.Speech.Synthesis.SpeechSynthesizer).Speak('${texto.replace("'", "")}')",
                )
                so.contains("mac") -> listOf("say", "-v", "Monica", texto)
                else -> listOf("espeak-ng", "-v", "es", texto)          // Linux: sudo apt install espeak-ng
            }
            runCatching { ProcessBuilder(orden).start() }
        }
    }
}
