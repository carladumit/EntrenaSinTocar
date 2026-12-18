package com.carladumit.entrenasintocar

/*
 * Palabras que puede decir el usuario y cómo se entiende lo que dice
 */

/** De dónde llega una orden */
enum class Origen(val texto: String) { VOZ("voz"), GESTO("gesto"), POSTURA("postura"), CARA("cara"), TOQUE("toque") }

/** Las seis acciones del mapa de órdenes. Da igual cómo se pidan: todas son lo mismo para la app. */
enum class Accion(val texto: String) {
    EMPEZAR("Empezar / seguir"),
    PAUSA("Pausa"),
    SIGUIENTE("Siguiente ejercicio"),
    TERMINAR("Terminar"),
    AYUDA("Ayuda"),
    FAVORITO("Favorito"),
    COLOCAR("Colocar esterilla"),   // Zona RA
    QUITAR("Quitar esterilla"),     // Zona RA
}

/**
 * Sinónimos de cada acción, SIN tildes y en minúsculas (la frase se normaliza igual antes de comparar).
 * Es una palabra suelta cada vez: «para» es pausa, pero «siguiente» y «sigue» son órdenes distintas.
 */
private val SINONIMOS: Map<Accion, Set<String>> = mapOf(
    Accion.PAUSA to setOf("pausa", "pausar", "para", "parar", "detente"),
    Accion.EMPEZAR to setOf("empezar", "empieza", "empezamos", "comenzar", "comienza", "sigue", "seguir", "continua", "continuar", "reanuda", "reanudar"),
    Accion.SIGUIENTE to setOf("siguiente", "proximo", "salta", "saltar"),
    Accion.TERMINAR to setOf("terminar", "termina", "acabar", "acaba", "finalizar", "finaliza"),
    Accion.AYUDA to setOf("ayuda", "ayudame", "socorro"),
    Accion.FAVORITO to setOf("favorito", "favorita", "favoritos", "favoritas"),
    Accion.COLOCAR to setOf("colocar", "coloca", "colocamos"),
    Accion.QUITAR to setOf("quitar", "quita", "quitamos"),
)

private fun sinTildes(s: String) = s.map {
    when (it) { 'á' -> 'a'; 'é' -> 'e'; 'í' -> 'i'; 'ó' -> 'o'; 'ú', 'ü' -> 'u'; else -> it }
}.joinToString("")

private fun limpiar(frase: String): String =
    sinTildes(frase.lowercase()).replace(Regex("[^\\p{L}\\p{N} ]"), " ").replace(Regex(" +"), " ").trim()

/**
 * Convierte lo que ha oído el reconocedor en una acción, o null si no entiende nada («no te he entendido»).
 * Recibe TODAS las alternativas y se queda con la primera (la más probable) que contenga una orden:
 * si el reconocedor oye «paro» como primera opción y «pausa» como segunda, la orden se entiende igualmente.
 */
fun interpretar(alternativas: List<String>): Accion? {
    for (frase in alternativas) {
        val palabras = limpiar(frase).split(" ")
        for ((accion, sinonimos) in SINONIMOS) {
            if (palabras.any { it in sinonimos }) return accion
        }
    }
    return null
}

/**
 * TODO lo que la app dice en voz alta. Está aquí, junto, por el requisito 5: la app no se obedece a sí misma.
 * Ninguna frase puede contener una palabra de SINONIMOS (por eso se dice «detenido» y no «pausa»,
 * «acabado» y no «terminar»…). Hay un test que lo comprueba con interpretar().
 */
object Frases {
    const val EN_MARCHA = "Entrenamiento en marcha"
    const val DETENIDO = "Entrenamiento detenido"
    const val OBJETIVO = "Objetivo conseguido. Cambiamos de ejercicio en tres segundos"
    const val ULTIMO_OBJETIVO = "Último objetivo conseguido. Resumen en tres segundos"
    const val FIN = "Entrenamiento acabado. Buen trabajo"
    const val AYUDA = "Puedes manejarme con la voz, con los brazos en cruz o tocando la pantalla. Las órdenes están escritas en pantalla"
    const val GUARDADO = "Rutina guardada entre tus preferidas"
    const val NO_ENTENDIDO = "No te he entendido"
    const val ESTERILLA_PUESTA = "Esterilla en su sitio"
    const val ESTERILLA_RETIRADA = "Esterilla retirada"
    fun ejercicio(paso: Paso) = "${paso.ejercicio.nombre}, ${paso.objetivo} repeticiones"
}

/** Texto de ayuda que se ve en pantalla  */
const val TEXTO_AYUDA =
    "Voz: «empezar» o «sigue» · «pausa» o «para» · «siguiente» · «terminar» · «ayuda» · «favorito» (en el Resumen) · «colocar» y «quitar» (en la Zona RA).\n" +
        "Gestos: ✋ palma abierta = pausa · 👍 pulgar arriba = siguiente ejercicio.\n" +
        "Postura: brazos en cruz 2 segundos para empezar, seguir o pausar.\n" +
        "Cara: sonríe 0,8 segundos en el Resumen para guardar como favorito.\n" +
        "Toque: todos los botones hacen lo mismo que la voz."
