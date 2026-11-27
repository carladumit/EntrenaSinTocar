package com.carladumit.entrenasintocar

/*
 * RUTINAS: Cada ejercicio sabe SU ángulo y SUS dos umbrales.
 * Para añadir un ejercicio nuevo: una línea en Ejercicio + usarlo en una Rutina.
 */

/**
 * Un ejercicio: su nombre, los dos umbrales del contador y cómo se mide el ángulo.
 * Los umbrales son lo que hay que CALIBRAR con datos propios (mirar el ángulo real en la pantalla).
 *   Sentadillas: los del Tema 6 (100° y 160°) con la rodilla izquierda.
 *   Zancadas: valores de partida (110° y 160°) con la rodilla más doblada. Calíbralos con tu cámara.
 */
enum class Ejercicio(
    val nombre: String,
    val abajo: Float,            // por debajo de estos grados se considera «abajo»
    val arriba: Float,           // por encima de estos se considera «arriba» y se suma la repetición
    val angulo: (Postura) -> Float?,
) {
    SENTADILLAS("Sentadillas", 100f, 160f, ::anguloRodilla),
    ZANCADAS("Zancadas", 110f, 160f, ::anguloMinimoRodillas),
}

/** Un ejercicio dentro de una rutina, con su objetivo de repeticiones. */
class Paso(val ejercicio: Ejercicio, val objetivo: Int)

class Rutina(val nombre: String, val ejercicios: List<Paso>) {
    val descripcion get() = ejercicios.joinToString(" + ") { " ${it.objetivo} ${it.ejercicio.nombre}" }
}

val RUTINA_SUAVE = Rutina(
    "Rutina suave",
    listOf(Paso(Ejercicio.SENTADILLAS, 8), Paso(Ejercicio.ZANCADAS, 8), Paso(Ejercicio.SENTADILLAS, 8)),
)
val RUTINA_INTENSA = Rutina(
    "Rutina intensa",
    listOf(Paso(Ejercicio.SENTADILLAS, 15), Paso(Ejercicio.ZANCADAS, 16), Paso(Ejercicio.SENTADILLAS, 20)),
)
val RUTINAS = listOf(RUTINA_SUAVE, RUTINA_INTENSA)
