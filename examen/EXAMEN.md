# Examen DI · Versión B · Carla Dumitrascu

## Enlaces
figma: https://www.figma.com/design/hhNLkLrWOAIYGYGHO8XRNB/Examen?node-id=0-1&p=f&t=Z52cQOiV17DBAfRy-0
github: https://github.com/carladumit/EntrenaSinTocar

## Parte 1
### Req. 1.4

Codigo del marco: 
Column(
verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top),
horizontalAlignment = Alignment.Start,
) {
// Child views.
}

El resto de hijos tienen un codigo similar, sea Column o Row.

Que falta para poder usarlo en el código:
1. Faltan los elementos internos (Child views). El código solo contiene un comentario, no incluye los componentes de la interfaz, por lo que no se mostraría nada si se pega tal cual.
2. Column debe estar dentro de una función @Composable para poder utilizarse en una aplicación Android con Jetpack Compose. El fragmento por sí solo no constituye una pantalla funcional.

### Req. 1.8
Cambios:

1. crear clase pantallabienveida.kt
2. Añadir BIENVENIDA a la enumeración y ponerla como pantalla inicial: ControlEntrenamiento.kt (linea 12 y 49)
3. añadir metodo marcarRutina)
4. en App.kt añadir la rama en el when (linea 40)
5. en pantallainicio.kt: sustituir el button (lineas 45-48)

Todo procede de Compose Multiplatform (ya presente en commonMain), sin dependencias nuevas:
Card + CardDefaults.cardColors (Material 3): tarjetas del consejo con esquinas redondeadas y color de fondo. Se usa surfaceVariant del tema, el tono lavanda grisáceo de la imagen, para que siga el tema de la app.
Button y OutlinedButton (Material 3): equivalen al botón morado relleno y al botón con borde de la imagen, todo aportado por Material 3.
Text con MaterialTheme.typography: títulos y textos con estilos del tema (headlineMedium, titleLarge, bodyLarge) en lugar de tamaños fijos.
Column, Row, Spacer, Modifier.weight: reproducen el auto layout de Figma. weight(1f) reparte el ancho a partes iguales entre las dos tarjetas.
TarjetaEjercicio: el componente de Figma como función @Composable con los textos como parámetros.
Compose en commonMain: el mismo código sirve para ordenador y móvil.
El Spacer de 300 dp sustituye al hueco flexible de la imagen: App envuelve las pantallas en una columna con verticalScroll, donde weight no puede ocupar el espacio restante.

Otra herramienta: Flutter también genera interfaces gráficas multiplataforma. La diferencia principal es que Flutter dibuja todo con su propio motor de renderizado y su propio lenguaje, mientras que Compose Multiplatform usa Kotlin, integrado con el código y las bibliotecas de Android y JVM que ya emplea este proyecto.

## Parte 2

### Req. 2.1
El valor aparece en tres sitios, todos en shared/src/commonMain/kotlin/com/carladumit/entrenasintocar/
- en Cuerpo.kt, función visible: fun visible(parte: Parte): Punto? = puntos[parte]?.takeIf { it.confianza > 0.5f }
- en Esqueleto.kt: p.puntos.values.filter { it.confianza > 0.5f }.forEach { drawCircle(Color.White, 8f, it.enPantalla()) }
- en MarcadorEncuadre.kt, función encuadre: if (p == null || p.puntos.values.none { it.confianza > 0.5f }) return Encuadre.SIN_PERSONA
  
Aumenta el error de falsos positivos. Al bajar el umbral se aceptan puntos con menos certeza, de modo que algunos que no se ven realmente se consideran visibles. 
Los falsos negativos disminuyen, porque se descartan menos puntos válidos. Por lo que el marcador puede mostrar «Te veo bien» con el cuerpo parcialmente fuera de plano, o
el ángulo medido puede ser menos fiable y ocasionar repeticiones mal contadas.

## 2.2 Indicador de voz
Archivos y líneas:
- En voz.kt linea 6
- en indicadorMicro.kt linea 30


## 2.3 Voz
Archivos y líneas: 
- en ordenes.kt: linea 18, 27, 32, 72, 76-79.
- en ControlEntrenamiento.kt: linea 116
- en PantallaEntrenamiento.kt: 135-138
Frases que he tenido que cambiar para que la app no diga órdenes: Ninguna frase necesita cambiarse.

## 2.4 Ejercicios
Archivos y líneas:
- en ControlEntrenamiento.kt: linea 25 const val CRUZ_MS = 3000L
- en BrazosEnCruz.kt: linea 17 (se cambia por una constante)
-  en PantallaEntrenamiento.kt: 41,42, 93
- en Ordenes.kt: 78
- Documentación del proyecto: también dicen «2 s»: README.md (líneas 21, 28 y 29)

## 2.5 Pruebas
Pruebas añadidas o cambiadas y por qué:
Prueba existente que obliga a cambiarse: brazosEnCruzEmpiezaYDespuesPausa:
Comprobaba que mantener los brazos en cruz 2 s empezaba y pausaba. Al pasar CRUZ_MS de 2000 a 3000 ms, ese requisito cambia: con 2 s ya no se emite la orden y la prueba fallaría aunque la app fuese correcta. Se actualiza a 3000 ms (y el caso «no basta» pasa de 1,5 s a 2,5 s) para que siga verificando el comportamiento pedido. Es un cambio de la expectativa, no de lo que se prueba: sigue comprobando que la postura da la orden con origen POSTURA y que alterna empezar y pausa.

Nuevas pruebas en ControlTest.kt, que prueban el correcto funcionamiento con el nuevo cambio de 2 a 3 segundos:
-     @Test fun brazosEnCruz2Coma5SegundosNoPausa() 
-     @Test fun brazosEnCruz3SegundosPausa() 
-     @Test fun laBarraDeCruzSeLlenaEnTresSegundos()

Pruebas de la orden nueva y del sinónimo, en InterpretarTest:
- @Test fun vamosEsEmpezar() = assertEquals(Accion.EMPEZAR, orden("vamos"))
- @Test fun cuantas() = assertEquals(Accion.CUANTAS, orden("¿Cuántas?"))
  
Pruebas nuevas: «vamos» se interpreta como empezar; «cuántas» se interpreta como la orden nueva y la app responde «Llevas N de M» respetando el enfriamiento de 1 s; 2,5 s de brazos en cruz no pausa; 3 s sí; la barra de progreso marca 0,5 a 1,5 s.