package com.carladumit.entrenasintocar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Lo que la escena de RA cuenta a la pantalla (Tema 8). */
class EstadoRA(
    val sueloEncontrado: Boolean = false,
    val colocado: Boolean = false,
    val distanciaM: Float? = null,   // del móvil a la esterilla, en metros
    val aviso: String? = null,       // poca luz, movimiento brusco…
)

/**
 * Petición de colocar la esterilla. [numero] cambia en cada petición (la escena reacciona al cambio).
 * [x] e [y] son el punto tocado en píxeles de la escena; null = centro de la escena (orden de voz o botón).
 */
class PeticionColocar(val numero: Int = 0, val x: Float? = null, val y: Float? = null)

/** Qué tiene que hacer el usuario para que se encuentre el suelo. Cambia entre móvil y escritorio. */
expect val comoBuscar: String

/** Qué tiene que hacer el usuario para colocar el objeto: tocar la pantalla o hacer clic. */
expect val comoColocar: String

/** "Compatible", "No compatible" o "Hay que instalar los servicios de RA". */
@Composable
expect fun compatibilidadRA(): String

/**
 * Escena de RA con la cámara TRASERA.
 * @param colocar cada vez que cambia su número, se coloca la esterilla (en el punto indicado o en el centro).
 * @param quitar cada vez que este número cambia, se quita la esterilla.
 * @param alTocar el usuario ha tocado la escena en (x, y): el control decide si se coloca (llega como orden por toque).
 */
@Composable
expect fun EscenaRA(
    modifier: Modifier,
    colocar: PeticionColocar,
    quitar: Int,
    alTocar: (Float, Float) -> Unit,
    alCambiar: (EstadoRA) -> Unit,
)
