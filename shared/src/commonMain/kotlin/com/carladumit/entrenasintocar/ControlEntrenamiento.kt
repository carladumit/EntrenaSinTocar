package com.carladumit.entrenasintocar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.TimeSource

/** Las pantallas de la app. */
enum class Pantalla { INICIO, ZONA_RA, ENTRENAMIENTO, RESUMEN }

/** LISTO = acabo de entrar y aún no he empezado. LISTO y PAUSA no cuentan; solo MARCHA cuenta. */
enum class Estado { LISTO, MARCHA, PAUSA }

/** Una orden aceptada, con su origen (para el Resumen). */
class OrdenRecibida(val accion: Accion, val origen: Origen)

/** Lo que se hizo en un ejercicio (para el Resumen). */
class Resultado(val ejercicio: Ejercicio, val hechas: Int, val objetivo: Int)

const val ENFRIAMIENTO_MS = 1000L   // la misma acción repetida en menos de esto se ignora
const val AVANCE_MS = 3000L         // tras llegar al objetivo, se espera esto antes de pasar al siguiente
const val CRUZ_MS = 2000L           // los brazos en cruz se mantienen esto para que cuente como orden
const val SONRISA_MS = 800L         // la sonrisa se mantiene esto para guardar como favorito (Tema 7, Paso 4)
const val CONFIANZA_GESTO = 0.6f    // un gesto solo vale con esta confianza (Tema 7, Paso 2)
const val GESTO_IMAGENES = 5        // imágenes seguidas con el mismo gesto para confirmarlo (Tema 7, Paso 2)

/** Reloj en milisegundos. Los tests lo cambian por uno falso para no tener que esperar de verdad. */
internal fun relojPorDefecto(): Long = marcaInicial.elapsedNow().inWholeMilliseconds
private val marcaInicial = TimeSource.Monotonic.markNow()

/**
 * EL CEREBRO DE LA APP (requisito 1). Vive en commonMain, así que es el mismo en Android y en escritorio.
 *
 * Todo lo que el usuario puede pedir entra por UN solo método: [recibir], con su [Origen].
 * Aquí se decide qué pasa, se aplica el enfriamiento de 1 s y se guarda el historial.
 * Las pantallas NO tienen lógica: solo muestran las propiedades de esta clase y llaman a [recibir].
 *
 * Las propiedades son estado de Compose (mutableStateOf): cuando cambian, la pantalla se repinta sola.
 * Es la misma idea que `estado` en el Reconocedor del Tema 5.
 *
 * @param hablar lo que la app dice en voz alta (la pantalla le pasa el Hablante del Tema 5).
 * @param reloj milisegundos actuales; inyectable para los tests.
 */
class ControlEntrenamiento(
    private val hablar: (String) -> Unit = {},
    private val reloj: () -> Long = ::relojPorDefecto,
) {
    // ---------- Estado que ve la pantalla (solo lectura desde fuera) ----------
    var pantalla by mutableStateOf(Pantalla.INICIO)
        private set
    var rutina by mutableStateOf(RUTINA_SUAVE)
        private set
    var indice by mutableIntStateOf(0)                 // en qué ejercicio de la rutina vamos
        private set
    var estado by mutableStateOf(Estado.LISTO)
        private set
    var repeticiones by mutableIntStateOf(0)           // del ejercicio actual
        private set
    var abajo by mutableStateOf(false)                 // ¿está ahora en la parte baja del movimiento?
        private set
    var objetivoCumplido by mutableStateOf(false)      // llegó al objetivo y se espera el avance
        private set
    var cuentaAtras by mutableIntStateOf(0)            // segundos que faltan para el avance automático
        private set
    var tiempoMs by mutableLongStateOf(0L)             // tiempo en marcha (no cuenta la pausa)
        private set
    var postura by mutableStateOf<Postura?>(null)      // la última que dio la cámara
        private set
    var progresoCruz by mutableFloatStateOf(0f)        // 0..1: la barra de la postura de pausa
        private set
    var resultados by mutableStateOf(listOf<Resultado>())
        private set
    var ultimasOrdenes by mutableStateOf(listOf<OrdenRecibida>())
        private set
    var ayudaVisible by mutableStateOf(false)
        private set
    var favorito by mutableStateOf(false)
        private set
    var ultimaFrase by mutableStateOf("")              // lo último que se oyó, tal cual
        private set
    var mensaje by mutableStateOf("")                  // avisos como «No te he entendido»
        private set

    // ---- Tema 7: gestos y cara ----
    var gestoViendo by mutableStateOf("None")          // gesto que se ve ahora (para el componente «Acción mantenida»)
        private set
    var progresoGesto by mutableFloatStateOf(0f)       // 0..1 hasta confirmar el gesto
        private set
    var progresoSonrisa by mutableFloatStateOf(0f)     // 0..1 hasta cumplir SONRISA_MS
        private set

    // ---- Tema 8: Zona RA ----
    var estadoRA by mutableStateOf(EstadoRA())         // lo último que contó la escena de RA
        private set
    var peticionColocar by mutableStateOf(PeticionColocar())   // la escena coloca cuando cambia
        private set
    var peticionQuitar by mutableIntStateOf(0)         // la escena quita cuando cambia
        private set

    val paso: Paso get() = rutina.ejercicios[indice]

    /** El ejercicio que viene después del actual, o null si es el último. */
    val siguientePaso: Paso? get() = rutina.ejercicios.getOrNull(indice + 1)

    // ---------- Estado interno (la pantalla no lo necesita) ----------
    private var contador = ContadorRepeticiones(paso.ejercicio.abajo, paso.ejercicio.arriba)
    private var cruz = PosturaMantenida(CRUZ_MS)       // Tema 6: cuenta los 2 s de brazos en cruz
    private var avanceEn: Long? = null                 // instante del avance automático (null = no hay)
    private var ultimoTick = 0L
    private var estabilizador = Estabilizador(GESTO_IMAGENES)   // Tema 7: un gesto = varias imágenes seguidas
    private var sonriendoDesde: Long? = null
    private var esperarSoltar = false                  // tras un favorito hay que dejar de sonreír
    private var puntoPendiente: Pair<Float, Float>? = null     // dónde se tocó el suelo (Zona RA)
    private val ultimaVez = mutableMapOf<Accion, Long>()   // cuándo se aceptó cada acción por última vez

    // =====================================================================================
    // 1. ENTRADA ÚNICA DE ÓRDENES
    // =====================================================================================

    /**
     * Voz, postura y toque llegan aquí. Devuelve true si la orden se ha aplicado.
     * Se ignora (false) si:
     *  - es la misma acción que hace menos de 1 s, venga de donde venga (enfriamiento), o
     *  - no tiene sentido en este momento (p. ej. «pausa» cuando ya está en pausa).
     */
    fun recibir(accion: Accion, origen: Origen): Boolean {
        val ahora = reloj()
        val previa = ultimaVez[accion]
        if (previa != null && ahora - previa < ENFRIAMIENTO_MS) return false

        val entrenando = pantalla == Pantalla.ENTRENAMIENTO
        val aplicada = when (accion) {
            Accion.EMPEZAR -> if (entrenando && estado != Estado.MARCHA) { empezar(ahora); true } else false
            Accion.PAUSA -> if (entrenando && estado == Estado.MARCHA) { pausar(); true } else false
            Accion.SIGUIENTE -> if (entrenando) { pasarAlSiguiente(); true } else false
            Accion.TERMINAR -> if (entrenando) { terminar(); true } else false
            Accion.AYUDA -> { ayudaVisible = !ayudaVisible; if (ayudaVisible) hablar(Frases.AYUDA); true }
            Accion.FAVORITO ->
                if (pantalla == Pantalla.RESUMEN) { favorito = !favorito; if (favorito) hablar(Frases.GUARDADO); true } else false
            // Zona RA: colocar solo con suelo encontrado, quitar solo con la esterilla colocada.
            Accion.COLOCAR ->
                if (pantalla == Pantalla.ZONA_RA && estadoRA.sueloEncontrado) {
                    val punto = puntoPendiente
                    peticionColocar = PeticionColocar(peticionColocar.numero + 1, punto?.first, punto?.second)
                    true
                } else false
            Accion.QUITAR ->
                if (pantalla == Pantalla.ZONA_RA && estadoRA.colocado) { peticionQuitar++; true } else false
        }
        puntoPendiente = null
        if (aplicada) {
            ultimaVez[accion] = ahora
            ultimasOrdenes = ultimasOrdenes + OrdenRecibida(accion, origen)
        }
        return aplicada
    }

    /**
     * Lo que ha oído el reconocedor (todas las alternativas). Es el único sitio que llama a interpretar().
     * Si no hay orden en ninguna alternativa: «No te he entendido», en pantalla y en voz alta.
     * También lo usa el campo de orden escrita (para probar sin micrófono).
     */
    fun alOirVoz(alternativas: List<String>) {
        ultimaFrase = alternativas.firstOrNull() ?: ""
        val accion = interpretar(alternativas)
        if (accion == null) {
            mensaje = "No te he entendido"
            hablar(Frases.NO_ENTENDIDO)
            return
        }
        mensaje = if (recibir(accion, Origen.VOZ)) "" else "Orden «${accion.texto}» ignorada ahora"
    }

    // =====================================================================================
    // 2. LA CÁMARA: contar repeticiones y detectar los brazos en cruz
    // =====================================================================================

    /** La pantalla de entrenamiento llama a esto con cada postura de la cámara (o del maniquí). */
    fun nuevaPostura(p: Postura) {
        if (pantalla != Pantalla.ENTRENAMIENTO) return
        postura = p
        val ahora = reloj()

        // 1) Brazos en cruz 2 s = orden. SIEMPRE se mira, también en pausa: es la que la quita (Tema 6, Paso 5).
        //    Si está en marcha, la postura significa PAUSA; si no, EMPEZAR. Entra por recibir() como cualquier orden.
        if (cruz.actualizar(brazosEnCruz(p), ahora)) {
            recibir(if (estado == Estado.MARCHA) Accion.PAUSA else Accion.EMPEZAR, Origen.POSTURA)
        }
        progresoCruz = cruz.progreso

        // 2) Solo se cuenta con datos fiables (requisito 4): en marcha Y viéndote entero (Marcador de encuadre).
        if (estado == Estado.MARCHA && !objetivoCumplido && encuadre(p) == Encuadre.CORRECTO) {
            paso.ejercicio.angulo(p)?.let { contador.nuevoAngulo(it) }
            abajo = contador.abajo
            repeticiones = contador.repeticiones
            if (repeticiones >= paso.objetivo) objetivoAlcanzado(ahora)
        }
    }

    // =====================================================================================
    // 2b. GESTOS Y CARA (Tema 7): también entran por recibir()
    // =====================================================================================

    /**
     * Un gesto de la cámara (uno por imagen). ✋ palma abierta = pausa, 👍 pulgar arriba = siguiente ejercicio.
     * Solo vale con confianza suficiente y mantenido varias imágenes seguidas (Estabilizador, Tema 7).
     * Mientras se mantienen los brazos en cruz no se miran los gestos: las manos abiertas de esa postura
     * no deben pausar y luego (con la cruz) volver a empezar.
     */
    fun nuevoGesto(g: Gesto) {
        if (pantalla != Pantalla.ENTRENAMIENTO) return
        if (progresoCruz > 0f) { gestoViendo = "None"; progresoGesto = 0f; return }
        val nombre = if (g.confianza > CONFIANZA_GESTO) g.nombre else "None"
        gestoViendo = nombre
        if (estabilizador.confirmar(nombre)) {
            when (nombre) {
                "Open_Palm" -> recibir(Accion.PAUSA, Origen.GESTO)
                "Thumb_Up" -> recibir(Accion.SIGUIENTE, Origen.GESTO)
            }
        }
        progresoGesto = estabilizador.progreso
    }

    /**
     * La cara de la cámara frontal (una por imagen). En el Resumen, sonreír [SONRISA_MS] ms seguidos
     * guarda como favorito (Tema 7, Paso 4). Después hay que dejar de sonreír (menos de 30 %) para repetir.
     */
    fun nuevaCara(c: Cara) {
        if (pantalla != Pantalla.RESUMEN) return
        val ahora = reloj()
        val sonrisa = if (c.hayCara) c.sonrisa else 0f
        when {
            esperarSoltar -> { if (sonrisa < 0.3f) esperarSoltar = false; progresoSonrisa = 0f }
            sonrisa > 0.8f -> {
                val inicio = sonriendoDesde ?: ahora.also { sonriendoDesde = it }
                progresoSonrisa = ((ahora - inicio).toFloat() / SONRISA_MS).coerceAtMost(1f)
                if (progresoSonrisa >= 1f) {
                    recibir(Accion.FAVORITO, Origen.CARA)
                    esperarSoltar = true; sonriendoDesde = null; progresoSonrisa = 0f
                }
            }
            else -> { sonriendoDesde = null; progresoSonrisa = 0f }
        }
    }

    // =====================================================================================
    // 2c. ZONA RA (Tema 8)
    // =====================================================================================

    /** La escena de RA cuenta cómo va (suelo, colocado, distancia). Avisa en voz alta al colocar y al quitar. */
    fun nuevoEstadoRA(e: EstadoRA) {
        if (pantalla != Pantalla.ZONA_RA) return
        if (!estadoRA.colocado && e.colocado) hablar(Frases.ESTERILLA_PUESTA)
        if (estadoRA.colocado && !e.colocado) hablar(Frases.ESTERILLA_RETIRADA)
        estadoRA = e
    }

    /** El usuario ha tocado el suelo de la escena en (x, y): es la orden «colocar» con origen toque. */
    fun tocarSuelo(x: Float, y: Float) {
        puntoPendiente = x to y
        recibir(Accion.COLOCAR, Origen.TOQUE)
        puntoPendiente = null      // si se ignoró (enfriamiento), que no quede para la próxima orden
    }

    /** Entrar en la Zona RA (cámara trasera). Lo llama el botón de Inicio. */
    fun irAZonaRA() {
        estadoRA = EstadoRA()
        peticionColocar = PeticionColocar()
        peticionQuitar = 0
        mensaje = ""
        ultimaFrase = ""
        ayudaVisible = false
        pantalla = Pantalla.ZONA_RA
    }

    /**
     * Botón «+1 repetición»: corrige a mano lo que la cámara no ha contado.
     * Solo vale en marcha y antes de llegar al objetivo (en pausa no se cuenta, igual que con la cámara).
     * No es una orden del mapa, así que no pasa por recibir() ni aparece en «Últimas órdenes».
     */
    fun sumarRepeticionManual() {
        if (pantalla != Pantalla.ENTRENAMIENTO || estado != Estado.MARCHA || objetivoCumplido) return
        contador.sumarManual()
        repeticiones = contador.repeticiones
        if (repeticiones >= paso.objetivo) objetivoAlcanzado(reloj())   // también dispara el aviso y el avance automático
    }

    // =====================================================================================
    // 3. EL RELOJ: tiempo y avance automático (requisito 3)
    // =====================================================================================

    /** La pantalla lo llama unas 5 veces por segundo (un LaunchedEffect con delay). */
    fun tick() {
        val ahora = reloj()
        if (estado == Estado.MARCHA && pantalla == Pantalla.ENTRENAMIENTO) tiempoMs += ahora - ultimoTick
        ultimoTick = ahora
        val aviso = avanceEn
        if (aviso != null) {
            cuentaAtras = ((aviso - ahora + 999) / 1000).toInt().coerceAtLeast(0)
            // Solo avanza si sigue en marcha: si el usuario pidió pausa, avanceEn ya es null.
            if (ahora >= aviso && estado == Estado.MARCHA) pasarAlSiguiente()
        }
    }

    // =====================================================================================
    // 4. LO QUE PASA AL APLICAR CADA ORDEN (todo privado: solo se llega por recibir())
    // =====================================================================================

    /** Entrar en la pantalla de entrenamiento con una rutina. Lo llaman los botones de Inicio. */
    fun elegirRutina(r: Rutina) {
        rutina = r
        indice = 0
        resultados = emptyList()
        ultimasOrdenes = emptyList()
        tiempoMs = 0
        estado = Estado.LISTO
        favorito = false
        ayudaVisible = false
        mensaje = ""
        ultimaFrase = ""
        postura = null
        progresoCruz = 0f
        cruz = PosturaMantenida(CRUZ_MS)
        estabilizador = Estabilizador(GESTO_IMAGENES)
        gestoViendo = "None"
        progresoGesto = 0f
        ultimaVez.clear()
        prepararEjercicio()
        ultimoTick = reloj()
        pantalla = Pantalla.ENTRENAMIENTO
        hablar(Frases.ejercicio(paso))
    }

    fun volverAlInicio() {
        pantalla = Pantalla.INICIO
        ayudaVisible = false
    }

    private fun empezar(ahora: Long) {
        ultimoTick = ahora
        estado = Estado.MARCHA
        // Si estaba en pausa justo tras llegar al objetivo, «seguir» significa pasar ya al siguiente ejercicio.
        if (objetivoCumplido) pasarAlSiguiente() else hablar(Frases.EN_MARCHA)
    }

    private fun pausar() {
        estado = Estado.PAUSA
        avanceEn = null          // la pausa cancela el avance automático
        cuentaAtras = 0
        hablar(Frases.DETENIDO)
    }

    private fun objetivoAlcanzado(ahora: Long) {
        objetivoCumplido = true
        avanceEn = ahora + AVANCE_MS
        cuentaAtras = (AVANCE_MS / 1000).toInt()
        val ultimo = indice + 1 >= rutina.ejercicios.size
        hablar(if (ultimo) Frases.ULTIMO_OBJETIVO else Frases.OBJETIVO)
    }

    private fun pasarAlSiguiente() {
        guardarResultado()
        if (indice + 1 >= rutina.ejercicios.size) {
            irAlResumen()
        } else {
            indice++
            prepararEjercicio()
            hablar(Frases.ejercicio(paso))
        }
    }

    private fun terminar() {
        guardarResultado()
        irAlResumen()
    }

    private fun irAlResumen() {
        pantalla = Pantalla.RESUMEN
        sonriendoDesde = null
        esperarSoltar = true          // si acabas sonriendo, no se guarda sola: primero deja de sonreír
        progresoSonrisa = 0f
        estado = Estado.PAUSA
        avanceEn = null
        hablar(Frases.FIN)
    }

    private fun guardarResultado() {
        resultados = resultados + Resultado(paso.ejercicio, repeticiones, paso.objetivo)
    }

    /** Contador nuevo con los umbrales del ejercicio que toca. */
    private fun prepararEjercicio() {
        contador = ContadorRepeticiones(paso.ejercicio.abajo, paso.ejercicio.arriba)
        repeticiones = 0
        abajo = false
        objetivoCumplido = false
        avanceEn = null
        cuentaAtras = 0
    }
}
