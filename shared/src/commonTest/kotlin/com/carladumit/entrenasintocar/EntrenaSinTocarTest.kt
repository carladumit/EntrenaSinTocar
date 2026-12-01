package com.carladumit.entrenasintocar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Cómo se entienden las frases (Tema 5: tests de interpretar). */
class InterpretarTest {
    private fun orden(frase: String) = interpretar(listOf(frase))

    @Test fun empezar() = assertEquals(Accion.EMPEZAR, orden("empezar"))
    @Test fun sigueEsEmpezar() = assertEquals(Accion.EMPEZAR, orden("sigue"))
    @Test fun pausaConSignosYMayusculas() = assertEquals(Accion.PAUSA, orden("¡Pausa!"))
    @Test fun paraEsPausa() = assertEquals(Accion.PAUSA, orden("para"))
    @Test fun siguiente() = assertEquals(Accion.SIGUIENTE, orden("siguiente"))
    @Test fun siguienteNoEsSigue() = assertEquals(Accion.SIGUIENTE, orden("siguiente ejercicio"))
    @Test fun sinonimoConTilde() = assertEquals(Accion.SIGUIENTE, orden("próximo"))
    @Test fun terminar() = assertEquals(Accion.TERMINAR, orden("terminar"))
    @Test fun ayuda() = assertEquals(Accion.AYUDA, orden("ayuda"))
    @Test fun favorito() = assertEquals(Accion.FAVORITO, orden("favorito"))
    @Test fun ordenDentroDeUnaFrase() = assertEquals(Accion.PAUSA, orden("oye haz una pausa"))
    @Test fun fraseCualquiera() = assertNull(orden("hola qué tal"))
    @Test fun fraseVacia() = assertNull(orden(""))
    @Test fun listaVacia() = assertNull(interpretar(emptyList()))
    @Test fun buscaEnTodasLasAlternativas() = assertEquals(Accion.PAUSA, interpretar(listOf("paro", "pausa")))
    @Test fun usaLaPrimeraAlternativaQueSirve() = assertEquals(Accion.AYUDA, interpretar(listOf("hola", "ayuda", "pausa")))

    @Test fun vamosEsEmpezar() = assertEquals(Accion.EMPEZAR, orden("vamos"))
    @Test fun cuantas() = assertEquals(Accion.CUANTAS, orden("¿Cuántas?"))

}

/** Los dos umbrales y las rutinas. */
class ContadorYRutinasTest {
    private fun contar(e: Ejercicio, vararg grados: Float) =
        ContadorRepeticiones(e.abajo, e.arriba).also { c -> grados.forEach { c.nuevoAngulo(it) } }.repeticiones

    @Test fun sentadillaCuentaConSusUmbrales() = assertEquals(1, contar(Ejercicio.SENTADILLAS, 175f, 90f, 175f))
    @Test fun sentadillaNoCuentaA105() = assertEquals(0, contar(Ejercicio.SENTADILLAS, 175f, 105f, 175f))
    @Test fun zancadaSiCuentaA105() = assertEquals(1, contar(Ejercicio.ZANCADAS, 175f, 105f, 175f))
    @Test fun tembloresNoCuentan() = assertEquals(1, contar(Ejercicio.SENTADILLAS, 175f, 99f, 101f, 99f, 159f, 161f, 159f, 161f))
    @Test fun zancadaUsaLaRodillaMasDoblada() {
        val p = posturaManiqui(175f, 0f)                       // las dos rodillas rectas
        assertEquals(175f, anguloMinimoRodillas(p)!!, 1f)
        val unaDoblada = posturaManiqui(90f, 0f).puntos.filterKeys { it.name.endsWith("_IZQ") } +
            p.puntos.filterKeys { it.name.endsWith("_DER") }   // izquierda doblada, derecha recta
        assertEquals(90f, anguloMinimoRodillas(Postura(unaDoblada))!!, 1f)
    }
    @Test fun rutinaSuave() = assertEquals(listOf(8, 8, 8), RUTINA_SUAVE.ejercicios.map { it.objetivo })
    @Test fun rutinaIntensa() = assertEquals(listOf(15, 16, 20), RUTINA_INTENSA.ejercicios.map { it.objetivo })
    @Test fun ordenDeEjercicios() =
        assertEquals(listOf(Ejercicio.SENTADILLAS, Ejercicio.ZANCADAS, Ejercicio.SENTADILLAS), RUTINA_SUAVE.ejercicios.map { it.ejercicio })
}

/** Banco de pruebas: un control con reloj falso (t, en ms) y una lista de todo lo que «dice» en voz alta. */
private class Banco {
    var t = 0L
    val dicho = mutableListOf<String>()
    val control = ControlEntrenamiento(hablar = { dicho += it }, reloj = { t })

    /** Una sentadilla completa: de pie → abajo → de pie. */
    fun sentadilla() { for (g in listOf(175f, 90f, 175f)) { t += 100; control.nuevaPostura(posturaManiqui(g, 0f)) } }

    /** Mantiene los brazos en cruz [ms] milisegundos (de 100 en 100, como la cámara). */
    fun cruz(ms: Long) { val fin = t + ms; while (t < fin) { control.nuevaPostura(posturaManiqui(175f, 90f)); t += 100 }; control.nuevaPostura(posturaManiqui(175f, 90f)) }
    fun bajarBrazos() { t += 100; control.nuevaPostura(posturaManiqui(175f, 0f)) }

    /** Elige la rutina suave y empieza. */
    fun empezado() = apply { control.elegirRutina(RUTINA_SUAVE); control.recibir(Accion.EMPEZAR, Origen.TOQUE) }
}

class ControlTest {
    @Test fun enfriamientoIgnoraLaMismaAccionEnMenosDeUnSegundo() {
        val b = Banco(); b.control.elegirRutina(RUTINA_SUAVE)
        assertTrue(b.control.recibir(Accion.AYUDA, Origen.VOZ))
        b.t = 500
        assertFalse(b.control.recibir(Accion.AYUDA, Origen.TOQUE))   // otro origen, misma acción: ignorada
        assertTrue(b.control.ayudaVisible)
        b.t = 1000
        assertTrue(b.control.recibir(Accion.AYUDA, Origen.TOQUE))    // ya ha pasado 1 s
        assertFalse(b.control.ayudaVisible)
    }

    @Test fun accionesDistintasNoSeBloqueanEntreSi() {
        val b = Banco().empezado()
        assertTrue(b.control.recibir(Accion.PAUSA, Origen.VOZ))      // en el mismo instante que EMPEZAR
        assertEquals(Estado.PAUSA, b.control.estado)
    }

    @Test fun empezarPorVozGuardaElOrigen() {
        val b = Banco(); b.control.elegirRutina(RUTINA_SUAVE)
        b.control.alOirVoz(listOf("empezar"))
        assertEquals(Estado.MARCHA, b.control.estado)
        assertEquals(Origen.VOZ, b.control.ultimasOrdenes.last().origen)
    }

    @Test fun noTeHeEntendido() {
        val b = Banco(); b.control.elegirRutina(RUTINA_SUAVE)
        b.control.alOirVoz(listOf("hola qué tal"))
        assertEquals(Estado.LISTO, b.control.estado)
        assertEquals("No te he entendido", b.control.mensaje)
        assertTrue(Frases.NO_ENTENDIDO in b.dicho)
    }

    @Test fun enPausaOAntesDeEmpezarNoCuenta() {
        val b = Banco(); b.control.elegirRutina(RUTINA_SUAVE)
        b.sentadilla()                                               // LISTO
        assertEquals(0, b.control.repeticiones)
        b.control.recibir(Accion.EMPEZAR, Origen.TOQUE)
        b.sentadilla()
        assertEquals(1, b.control.repeticiones)
        b.control.recibir(Accion.PAUSA, Origen.TOQUE)
        b.sentadilla()                                               // PAUSA
        assertEquals(1, b.control.repeticiones)
    }

    @Test fun sinEncuadreCorrectoNoCuenta() {
        val b = Banco().empezado()
        fun sinHombros(g: Float) = Postura(posturaManiqui(g, 0f).puntos - Parte.HOMBRO_IZQ - Parte.HOMBRO_DER)
        for (g in listOf(175f, 90f, 175f)) { b.t += 100; b.control.nuevaPostura(sinHombros(g)) }
        assertEquals(0, b.control.repeticiones)
        assertEquals(Encuadre.PARCIAL, encuadre(b.control.postura))
    }

    @Test fun avanceAutomaticoALos3Segundos() {
        val b = Banco().empezado()
        repeat(8) { b.sentadilla() }
        assertTrue(b.control.objetivoCumplido)
        assertTrue(Frases.OBJETIVO in b.dicho)                       // lo anuncia en voz alta
        b.t += 2999; b.control.tick()
        assertEquals(0, b.control.indice)                            // aún no
        b.t += 1; b.control.tick()
        assertEquals(1, b.control.indice)                            // ya: zancadas
        assertEquals(0, b.control.repeticiones)
        assertEquals(Ejercicio.ZANCADAS, b.control.paso.ejercicio)
    }

    @Test fun pausaCancelaElAvanceYSeguirLoRetoma() {
        val b = Banco().empezado()
        repeat(8) { b.sentadilla() }
        b.control.recibir(Accion.PAUSA, Origen.VOZ)
        b.t += 5000; b.control.tick()
        assertEquals(0, b.control.indice)                            // no ha avanzado
        assertEquals(Estado.PAUSA, b.control.estado)
        b.control.recibir(Accion.EMPEZAR, Origen.TOQUE)              // «seguir» tras el objetivo = ir al siguiente
        assertEquals(1, b.control.indice)
        assertEquals(Estado.MARCHA, b.control.estado)
    }

    @Test fun brazosEnCruzEmpiezaYDespuesPausa() {
        val b = Banco(); b.control.elegirRutina(RUTINA_SUAVE)
        b.cruz(2500)
        assertEquals(Estado.LISTO, b.control.estado)                 // 2,5 s no basta
        b.bajarBrazos()
        b.cruz(3000)
        assertEquals(Estado.MARCHA, b.control.estado)                // 3 s: empezar
        assertEquals(Origen.POSTURA, b.control.ultimasOrdenes.last().origen)
        b.bajarBrazos()
        b.cruz(3000)
        assertEquals(Estado.PAUSA, b.control.estado)                 // otros 3 s: pausa
        assertEquals(Accion.PAUSA, b.control.ultimasOrdenes.last().accion)
    }

    @Test fun elTiempoNoCuentaEnPausa() {
        val b = Banco().empezado()
        b.t = 2000; b.control.tick()
        assertEquals(2000L, b.control.tiempoMs)
        b.control.recibir(Accion.PAUSA, Origen.TOQUE)
        b.t = 5000; b.control.tick()
        assertEquals(2000L, b.control.tiempoMs)
    }

    @Test fun siguienteSaltaDeEjercicioYGuardaLoHecho() {
        val b = Banco().empezado()
        b.sentadilla()
        b.control.recibir(Accion.SIGUIENTE, Origen.VOZ)
        assertEquals(1, b.control.indice)
        assertEquals(1, b.control.resultados.single().hechas)
    }

    @Test fun terminarLlevaAlResumenYFavoritoSoloAhi() {
        val b = Banco().empezado()
        assertFalse(b.control.recibir(Accion.FAVORITO, Origen.VOZ))  // fuera del Resumen no hace nada
        b.sentadilla()
        b.control.recibir(Accion.TERMINAR, Origen.TOQUE)
        assertEquals(Pantalla.RESUMEN, b.control.pantalla)
        assertEquals(1, b.control.resultados.single().hechas)
        b.t += 1000
        b.control.alOirVoz(listOf("favorito"))
        assertTrue(b.control.favorito)
        assertEquals(Origen.VOZ, b.control.ultimasOrdenes.last().origen)
    }

    @Test fun terminarLaRutinaEntera() {
        val b = Banco().empezado()
        repeat(3) { b.control.recibir(Accion.SIGUIENTE, Origen.TOQUE); b.t += 1000 }
        assertEquals(Pantalla.RESUMEN, b.control.pantalla)
        assertEquals(3, b.control.resultados.size)
    }

    /** Requisito 5: la app no se obedece a sí misma. */
    @Test fun ningunaFraseDeLaAppContieneUnaOrden() {
        val fijas = listOf(
            Frases.EN_MARCHA, Frases.DETENIDO, Frases.OBJETIVO, Frases.ULTIMO_OBJETIVO,
            Frases.FIN, Frases.AYUDA, Frases.GUARDADO, Frases.NO_ENTENDIDO,
        )
        val deEjercicios = RUTINAS.flatMap { r -> r.ejercicios.map { Frases.ejercicio(it) } }
        for (f in fijas + deEjercicios) assertNull(interpretar(listOf(f)), "La app dice una orden: «$f»")
    }

    @Test fun ningunaFraseDichaEnUnaSesionCompletaContieneUnaOrden() {
        val b = Banco().empezado()
        repeat(8) { b.sentadilla() }
        b.t += 3000; b.control.tick()
        b.control.recibir(Accion.AYUDA, Origen.TOQUE)
        b.control.recibir(Accion.PAUSA, Origen.TOQUE)
        b.control.alOirVoz(listOf("hola"))
        b.control.recibir(Accion.TERMINAR, Origen.TOQUE)
        b.t += 1000
        b.control.recibir(Accion.FAVORITO, Origen.TOQUE)
        assertTrue(b.dicho.isNotEmpty())
        for (f in b.dicho) assertNull(interpretar(listOf(f)), "La app dice una orden: «$f»")
    }

    @Test fun brazosEnCruz2Coma5SegundosNoPausa() {
        val b = Banco().empezado()
        b.cruz(2500)
        assertEquals(Estado.MARCHA, b.control.estado)                // sigue en marcha
        assertEquals(1, b.control.ultimasOrdenes.size)               // solo el «empezar» inicial
    }

    @Test fun brazosEnCruz3SegundosPausa() {
        val b = Banco().empezado()
        b.cruz(3000)
        assertEquals(Estado.PAUSA, b.control.estado)
        assertEquals(Accion.PAUSA, b.control.ultimasOrdenes.last().accion)
        assertEquals(Origen.POSTURA, b.control.ultimasOrdenes.last().origen)
    }

    @Test fun laBarraDeCruzSeLlenaEnTresSegundos() {
        val b = Banco(); b.control.elegirRutina(RUTINA_SUAVE)
        b.cruz(1500)
        assertEquals(0.5f, b.control.progresoCruz, 0.01f)            // a 1,5 s, la mitad
    }
}
