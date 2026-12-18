import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.zip.ZipInputStream

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)          // Compose para el sistema en el que compilas
    implementation(libs.kotlinx.coroutines.swing)      // hilo principal de la ventana
}

compose.desktop {
    application {
        mainClass = "com.carladumit.entrenasintocar.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Deb, TargetFormat.Msi, TargetFormat.Dmg)
            packageName = "EntrenaSinTocar"
            packageVersion = "1.0.0"
        }
    }
}

// ---- Modelo de postura del Tema 6 (OpenCV Zoo). Se descarga una vez en ~/.di-modelos. ----
val descargarModelos = tasks.register("descargarModelos") {
    val carpeta = File(System.getProperty("user.home"), ".di-modelos")
    val archivos = mapOf(
        "pose_estimation_mediapipe_2023mar.onnx" to "https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/pose_estimation_mediapipe/pose_estimation_mediapipe_2023mar.onnx",
        // Tema 7: gestos (palma + mano) y cara/sonrisa
        "palm_detection_mediapipe_2023feb.onnx" to "https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/palm_detection_mediapipe/palm_detection_mediapipe_2023feb.onnx",
        "handpose_estimation_mediapipe_2023feb.onnx" to "https://media.githubusercontent.com/media/opencv/opencv_zoo/main/models/handpose_estimation_mediapipe/handpose_estimation_mediapipe_2023feb.onnx",
        "haarcascade_frontalface_default.xml" to "https://raw.githubusercontent.com/opencv/opencv/4.x/data/haarcascades/haarcascade_frontalface_default.xml",
        "haarcascade_smile.xml" to "https://raw.githubusercontent.com/opencv/opencv/4.x/data/haarcascades/haarcascade_smile.xml",
    )
    doLast {
        carpeta.mkdirs()
        for ((nombre, url) in archivos) {
            val destino = File(carpeta, nombre)
            if (!destino.exists() || destino.length() == 0L) {
                // Se descarga a un archivo .part y solo al terminar se renombra:
                // si la descarga se corta, no queda un modelo a medias que parezca bueno.
                val parcial = File(carpeta, "$nombre.part")
                uri(url).toURL().openStream().use { entrada -> parcial.outputStream().use { entrada.copyTo(it) } }
                destino.delete()
                check(parcial.renameTo(destino)) { "No se pudo guardar ${destino.path}" }
            }
        }
    }
}

// ---- Modelo de voz en español de Vosk del Tema 5 (unos 40 MB). Se descarga una vez en ~/.vosk. ----
val descargarModeloVoz = tasks.register("descargarModeloVoz") {
    val carpeta = File(System.getProperty("user.home"), ".vosk")
    val destino = File(carpeta, "vosk-model-small-es-0.42")
    doLast {
        if (!File(destino, "conf").exists()) {
            carpeta.mkdirs()
            val zip = File(carpeta, "modelo-es.zip")
            if (!zip.exists() || zip.length() == 0L) {
                uri("https://alphacephei.com/vosk/models/vosk-model-small-es-0.42.zip").toURL().openStream().use { entrada ->
                    zip.outputStream().use { salida -> entrada.copyTo(salida) }
                }
            }
            // Se descomprime usando ZipInputStream
            ZipInputStream(zip.inputStream()).use { zin ->
                var entrada = zin.nextEntry
                while (entrada != null) {
                    val archivo = File(carpeta, entrada.name)
                    check(archivo.canonicalPath.startsWith(carpeta.canonicalPath)) { "Ruta no permitida en el zip" }
                    if (entrada.isDirectory) {
                        archivo.mkdirs()
                    } else {
                        archivo.parentFile.mkdirs()
                        archivo.outputStream().use { zin.copyTo(it) }
                    }
                    entrada = zin.nextEntry
                }
            }
            zip.delete()
        }
    }
}

// Los dos modelos se descargan antes de compilar.
tasks.named("compileKotlin") { dependsOn(descargarModelos, descargarModeloVoz) }
