package com.carladumit.entrenasintocar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Banco de pruebas de la integración: control con reloj falso (t, en ms) y lo que «dice» en voz alta. */
private class BancoIntegracion {
    var t = 0L
    val dicho = mutableListOf<String>()
    val control = ControlEntrenamiento(hablar = { dicho += it }, reloj = { t })

    fun empezado() = apply { control.elegirRutina(RUTINA_SUAVE); control.recibir(Accion.EMPEZAR, Origen.TOQUE) }

    /** Manda [imagenes] imágenes seguidas con el mismo gesto (66 ms entre una y otra, como la cámara). */
    fun gesto(nombre: String, imagenes: Int = GESTO_IMAGENES, confianza: Float = 0.95f) {
        repeat(imagenes) { t += 66; control.nuevoGesto(Gesto(nombre, confianza)) }
    }

    /** Sonríe (o no) durante [ms] milisegundos, de 100 en 100; la última imagen cae justo en [ms]. */
    fun cara(sonrisa: Float, ms: Long, hayCara: Boolean = true) {
        var pasado = 0L
        while (pasado <= ms) { control.nuevaCara(Cara(hayCara, sonrisa, 1f, 1f)); t += 100; pasado += 100 }
        t -= 100
    }

    fun alResumen() = apply { empezado(); t += 1000; control.recibir(Accion.TERMINAR, Origen.TOQUE) }
    fun zonaRA() = apply { control.irAZonaRA() }
}

class GestosEnControlTest {
    @Test fun palmaAbiertaPausa() {
        val b = BancoIntegracion().empezado()
        b.gesto("Open_Palm")
        assertEquals(Estado.PAUSA, b.control.estado)
        assertEquals(Origen.GESTO, b.control.ultimasOrdenes.last().origen)
        assertEquals(Accion.PAUSA, b.control.ultimasOrdenes.last().accion)
    }

    @Test fun pulgarArribaPasaAlSiguiente() {
        val b = BancoIntegracion().empezado()
        b.gesto("Thumb_Up")
        assertEquals(1, b.control.indice)
        assertEquals(Origen.GESTO, b.control.ultimasOrdenes.last().origen)
        assertEquals(Accion.SIGUIENTE, b.control.ultimasOrdenes.last().accion)
    }

    @Test fun cuatroImagenesNoBastan() {
        val b = BancoIntegracion().empezado()
        b.gesto("Open_Palm", imagenes = GESTO_IMAGENES - 1)
        assertEquals(Estado.MARCHA, b.control.estado)
    }

    @Test fun gestoConPocaConfianzaNoCuenta() {
        val b = BancoIntegracion().empezado()
        b.gesto("Thumb_Up", imagenes = 20, confianza = 0.5f)
        assertEquals(0, b.control.indice)
    }

    @Test fun mantenerElGestoNoRepite() {
        val b = BancoIntegracion().empezado()
        b.gesto("Thumb_Up", imagenes = 40)
        assertEquals(1, b.control.indice)
    }

    @Test fun otrosGestosNoHacenNada() {
        val b = BancoIntegracion().empezado()
        b.gesto("Victory"); b.gesto("Closed_Fist"); b.gesto("Thumb_Down")
        assertEquals(Estado.MARCHA, b.control.estado)
        assertEquals(0, b.control.indice)
    }

    @Test fun elEnfriamientoVale_tambienEntreVozYGesto() {
        val b = BancoIntegracion().empezado()
        b.control.alOirVoz(listOf("siguiente"))          // voz
        b.gesto("Thumb_Up")                              // gesto menos de 1 s después: ignorado
        assertEquals(1, b.control.indice)
        assertEquals(2, b.control.ultimasOrdenes.size)   // empezar + siguiente
    }

    @Test fun conLosBrazosEnCruzNoSeMiranLosGestos() {
        val b = BancoIntegracion().empezado()
        b.control.nuevaPostura(posturaManiqui(175f, 90f)); b.t += 100
        b.control.nuevaPostura(posturaManiqui(175f, 90f))     // la cruz ya está en curso
        b.gesto("Open_Palm")                                  // las manos abiertas de la cruz
        assertEquals(Estado.MARCHA, b.control.estado)
    }

    @Test fun elGestoNoHaceNadaFueraDeEntrenamiento() {
        val b = BancoIntegracion()
        b.control.nuevoGesto(Gesto("Thumb_Up", 0.95f))
        assertEquals(0, b.control.indice)
        assertTrue(b.control.ultimasOrdenes.isEmpty())
    }
}

class CaraEnControlTest {
    @Test fun sonreirOchoCientosMsGuardaFavorito() {
        val b = BancoIntegracion().alResumen()
        b.cara(0f, 200)                                  // al llegar al Resumen: primero sin sonreír
        b.cara(0.95f, SONRISA_MS)
        assertTrue(b.control.favorito)
        assertEquals(Origen.CARA, b.control.ultimasOrdenes.last().origen)
        assertEquals(Accion.FAVORITO, b.control.ultimasOrdenes.last().accion)
    }

    @Test fun sonrisaMasCortaNoBasta() {
        val b = BancoIntegracion().alResumen()
        b.cara(0f, 200)
        b.cara(0.95f, SONRISA_MS - 200)
        assertFalse(b.control.favorito)
    }

    @Test fun sonrisaDebil_noCuenta() {
        val b = BancoIntegracion().alResumen()
        b.cara(0f, 200)
        b.cara(0.6f, 3000)
        assertFalse(b.control.favorito)
    }

    @Test fun mantenerLaSonrisaNoRepite() {
        val b = BancoIntegracion().alResumen()
        b.cara(0f, 200)
        b.cara(0.95f, 5000)
        assertTrue(b.control.favorito)                   // no se ha quitado al seguir sonriendo
        assertEquals(1, b.control.ultimasOrdenes.count { it.accion == Accion.FAVORITO })
    }

    @Test fun siLlegasSonriendoNoSeGuardaSola() {
        val b = BancoIntegracion().alResumen()
        b.cara(0.95f, 3000)
        assertFalse(b.control.favorito)
    }

    @Test fun sinCaraNoCuenta() {
        val b = BancoIntegracion().alResumen()
        b.cara(0f, 200)
        b.cara(0.95f, 2000, hayCara = false)
        assertFalse(b.control.favorito)
    }

    @Test fun elEnfriamientoVale_tambienEntreVozYCara() {
        val b = BancoIntegracion().alResumen()
        b.cara(0f, 200)
        b.control.alOirVoz(listOf("favorito"))           // voz: guarda
        b.cara(0.95f, SONRISA_MS)                        // cara menos de 1 s después: ignorada
        assertTrue(b.control.favorito)
    }

    @Test fun laCaraNoHaceNadaFueraDelResumen() {
        val b = BancoIntegracion().empezado()
        b.cara(0.95f, 2000)
        assertFalse(b.control.favorito)
    }
}

class ZonaRATest {
    @Test fun navegacion() {
        val b = BancoIntegracion()
        b.control.irAZonaRA()
        assertEquals(Pantalla.ZONA_RA, b.control.pantalla)
        b.control.volverAlInicio()
        assertEquals(Pantalla.INICIO, b.control.pantalla)
        b.control.irAZonaRA()
        b.control.elegirRutina(RUTINA_SUAVE)             // «ir a entrenar» tras el cambio de cámara
        assertEquals(Pantalla.ENTRENAMIENTO, b.control.pantalla)
    }

    @Test fun colocarSinSueloSeIgnora() {
        val b = BancoIntegracion().zonaRA()
        assertFalse(b.control.recibir(Accion.COLOCAR, Origen.VOZ))
        assertEquals(0, b.control.peticionColocar.numero)
    }

    @Test fun colocarConSuelo() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        assertTrue(b.control.recibir(Accion.COLOCAR, Origen.VOZ))
        assertEquals(1, b.control.peticionColocar.numero)
        assertNull(b.control.peticionColocar.x)          // por voz: centro de la escena
        assertEquals(Origen.VOZ, b.control.ultimasOrdenes.last().origen)
    }

    @Test fun tocarElSueloColocaEnEsePunto() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        b.control.tocarSuelo(120f, 340f)
        assertEquals(1, b.control.peticionColocar.numero)
        assertEquals(120f, b.control.peticionColocar.x)
        assertEquals(340f, b.control.peticionColocar.y)
        assertEquals(Origen.TOQUE, b.control.ultimasOrdenes.last().origen)
    }

    @Test fun elPuntoDelToqueNoSeQuedaParaLaVoz() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        b.control.tocarSuelo(120f, 340f)
        b.t += 1000
        b.control.alOirVoz(listOf("colocar"))
        assertEquals(2, b.control.peticionColocar.numero)
        assertNull(b.control.peticionColocar.x)
    }

    @Test fun elEnfriamientoVale_tambienEntreVozYToque() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        b.control.alOirVoz(listOf("colocar"))
        b.t += 500
        b.control.tocarSuelo(10f, 10f)                   // menos de 1 s después: ignorado
        assertEquals(1, b.control.peticionColocar.numero)
        assertNull(b.control.peticionColocar.x)
    }

    @Test fun quitarSoloConLaEsterillaColocada() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        assertFalse(b.control.recibir(Accion.QUITAR, Origen.VOZ))
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true, colocado = true, distanciaM = 2.5f))
        b.t += 1000
        b.control.alOirVoz(listOf("quitar"))
        assertEquals(1, b.control.peticionQuitar)
    }

    @Test fun laAppAnunciaCuandoColocaYCuandoQuita() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true, colocado = true, distanciaM = 2.5f))
        assertTrue(Frases.ESTERILLA_PUESTA in b.dicho)
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        assertTrue(Frases.ESTERILLA_RETIRADA in b.dicho)
    }

    @Test fun colocarYQuitarNoHacenNadaFueraDeLaZonaRA() {
        val b = BancoIntegracion().empezado()
        assertFalse(b.control.recibir(Accion.COLOCAR, Origen.VOZ))
        assertFalse(b.control.recibir(Accion.QUITAR, Origen.VOZ))
    }

    @Test fun lasOrdenesDeEntrenamientoNoHacenNadaEnLaZonaRA() {
        val b = BancoIntegracion().zonaRA()
        assertFalse(b.control.recibir(Accion.EMPEZAR, Origen.VOZ))
        assertFalse(b.control.recibir(Accion.SIGUIENTE, Origen.VOZ))
        assertFalse(b.control.recibir(Accion.FAVORITO, Origen.VOZ))
    }

    @Test fun entrarDeNuevoReiniciaLaEscena() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        b.control.recibir(Accion.COLOCAR, Origen.TOQUE)
        b.control.volverAlInicio(); b.control.irAZonaRA()
        assertEquals(0, b.control.peticionColocar.numero)
        assertFalse(b.control.estadoRA.sueloEncontrado)
    }
}

class MapaDeOrdenesTest {
    private fun orden(frase: String) = interpretar(listOf(frase))

    @Test fun colocar() = assertEquals(Accion.COLOCAR, orden("colocar"))
    @Test fun quitar() = assertEquals(Accion.QUITAR, orden("¡Quitar!"))
    @Test fun colocarNoEsQuitar() = assertEquals(Accion.COLOCAR, orden("coloca la esterilla"))
    @Test fun todasLasOrigenes() =
        assertEquals(listOf("voz", "gesto", "postura", "cara", "toque"), Origen.entries.map { it.texto })

    @Test fun lasFrasesNuevasNoContienenOrdenes() {
        for (f in listOf(Frases.ESTERILLA_PUESTA, Frases.ESTERILLA_RETIRADA)) {
            assertNull(interpretar(listOf(f)), "La app dice una orden: «$f»")
        }
    }

    @Test fun laAyudaCuentaTodasLasOrdenes() {
        for (palabra in listOf("colocar", "quitar", "palma", "pulgar", "sonríe", "brazos en cruz")) {
            assertTrue(palabra in TEXTO_AYUDA, "Falta «$palabra» en la ayuda")
        }
    }
}

class IntegracionCompletaTest {
    @Test fun sesionCompletaConTodosLosOrigenes() {
        val b = BancoIntegracion().zonaRA()
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true))
        b.control.alOirVoz(listOf("colocar"))                         // voz
        b.control.nuevoEstadoRA(EstadoRA(sueloEncontrado = true, colocado = true, distanciaM = 2.4f))
        b.t += 1000
        b.control.elegirRutina(RUTINA_SUAVE)                          // cambio de cámara y entrenar
        b.control.recibir(Accion.EMPEZAR, Origen.TOQUE)               // toque
        b.gesto("Thumb_Up")                                           // gesto: siguiente
        b.gesto("None", 2)
        b.t += 1000
        b.gesto("Open_Palm")                                          // gesto: pausa
        b.t += 1000
        b.control.alOirVoz(listOf("terminar"))                        // voz: terminar → Resumen
        assertEquals(Pantalla.RESUMEN, b.control.pantalla)
        b.cara(0f, 200); b.cara(0.95f, SONRISA_MS)                    // cara: favorito
        assertTrue(b.control.favorito)
        val origenes = b.control.ultimasOrdenes.map { it.origen }.toSet()
        assertTrue(Origen.TOQUE in origenes && Origen.GESTO in origenes && Origen.VOZ in origenes && Origen.CARA in origenes)
        for (f in b.dicho) assertNull(interpretar(listOf(f)), "La app dice una orden: «$f»")
    }
}
