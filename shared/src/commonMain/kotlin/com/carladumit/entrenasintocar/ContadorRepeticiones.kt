package com.carladumit.entrenasintocar

/**
 * Es el ContadorSentadillas del Tema 6, pero con los dos umbrales como parámetros
 * para poder usarlo también con las zancadas.
 *   ARRIBA --(ángulo < [abajoGrados])--> ABAJO --(ángulo > [arribaGrados])--> ARRIBA y suma 1
 * Entre los dos umbrales no cambia nada: ese margen (histéresis) evita que el temblor del modelo
 * cuente repeticiones falsas.
 */
class ContadorRepeticiones(private val abajoGrados: Float, private val arribaGrados: Float) {
    var repeticiones = 0
        private set
    var abajo = false
        private set

    fun nuevoAngulo(grados: Float) {
        if (!abajo && grados < abajoGrados) abajo = true
        else if (abajo && grados > arribaGrados) { abajo = false; repeticiones++ }
    }

    /** Suma una repetición a mano (botón «+1»). Se hace aquí para que la cámara siga contando desde ese número. */
    fun sumarManual() { repeticiones++ }
}
