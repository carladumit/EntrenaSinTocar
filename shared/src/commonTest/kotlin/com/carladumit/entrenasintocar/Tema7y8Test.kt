package com.carladumit.entrenasintocar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// ===== Tests del Tema 7 (gestos y cara) =====

class EstabilizadorTest {
    /** Pasa una secuencia de gestos y devuelve cuáles se confirmaron. */
    private fun confirmados(imagenes: Int, vararg gestos: String): List<String> {
        val e = Estabilizador(imagenes)
        return gestos.filter { e.confirmar(it) }
    }

    @Test fun cincoSeguidasConfirman() = assertEquals(listOf("Thumb_Up"), confirmados(5, *Array(5) { "Thumb_Up" }))
    @Test fun cuatroNoBastan() = assertEquals(emptyList(), confirmados(5, *Array(4) { "Thumb_Up" }))
    @Test fun mantenerNoRepite() = assertEquals(listOf("Thumb_Up"), confirmados(5, *Array(30) { "Thumb_Up" }))
    @Test fun soltarYVolverRepite() = assertEquals(
        listOf("Thumb_Up", "Thumb_Up"),
        confirmados(5, *Array(5) { "Thumb_Up" }, "None", *Array(5) { "Thumb_Up" }),
    )
    @Test fun unFalloReinicia() = assertEquals(emptyList(), confirmados(5, "Thumb_Up", "Thumb_Up", "Victory", "Thumb_Up", "Thumb_Up"))
    @Test fun ningunoNoSeConfirma() = assertEquals(emptyList(), confirmados(5, *Array(10) { "None" }))
    @Test fun progreso() {
        val e = Estabilizador(5)
        repeat(2) { e.confirmar("Victory") }
        assertEquals(0.4f, e.progreso, 0.001f)
        e.confirmar("None")
        assertEquals(0f, e.progreso)
    }
}

class NombresTest {
    @Test fun pulgar() = assertEquals("👍 Pulgar arriba", enCastellano("Thumb_Up"))
    @Test fun desconocido() = assertEquals("Sin gesto", enCastellano("None"))
    @Test fun todosTienenNombre() = assertTrue(GESTOS.drop(1).none { enCastellano(it) == "Sin gesto" })
    @Test fun ningunoSinNombre() = assertFalse(enCastellano("Victory") == "Sin gesto")
}

// ===== Tests del Tema 8 (realidad aumentada) =====

class FaseTest {
    @Test fun alEmpezarBusca() = assertEquals(FaseRA.BUSCANDO, faseRA(EstadoRA()))
    @Test fun conSueloListo() = assertEquals(FaseRA.LISTO, faseRA(EstadoRA(sueloEncontrado = true)))
    @Test fun colocado() = assertEquals(FaseRA.COLOCADO, faseRA(EstadoRA(sueloEncontrado = true, colocado = true)))
    @Test fun elAvisoMandaSobreTodo() =
        assertEquals(FaseRA.PROBLEMA, faseRA(EstadoRA(sueloEncontrado = true, colocado = true, aviso = "Hay poca luz")))
}

class DistanciaTest {
    @Test fun cerca() = assertEquals("Demasiado cerca", consejo(1.2f))
    @Test fun buena() = assertEquals("Distancia buena para entrenar", consejo(2.5f))
    @Test fun limiteBajo() = assertEquals("Distancia buena para entrenar", consejo(1.8f))
    @Test fun limiteAlto() = assertEquals("Distancia buena para entrenar", consejo(3.2f))
    @Test fun lejos() = assertEquals("Demasiado lejos", consejo(3.5f))
    @Test fun conComa() = assertEquals("2,3", metrosConComa(2.345f))
    @Test fun redondea() = assertEquals("2,4", metrosConComa(2.36f))
    @Test fun entero() = assertEquals("3,0", metrosConComa(3f))
}
