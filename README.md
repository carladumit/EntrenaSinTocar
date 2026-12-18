# EntrenaSinTocar

App de Kotlin Multiplatform para entrenar en casa con el móvil o el ordenador.
Cuenta sentadillas y zancadas con la cámara, obedece órdenes **habladas**, **gestos**, **posturas**, **sonrisas** y **toques**, y contesta hablando.
Paquete: `com.carladumit.entrenasintocar`. Un solo `commonMain` para Android y escritorio.

## Instrucciones de ejecución
1. Android Studio → *File → Open* → esta carpeta. Espera a que Gradle sincronice (la primera vez hace falta Internet).
2. **Ordenador:** ejecuta el módulo `desktopApp`.
   La primera vez descarga los modelos de postura, gestos y cara (`~/.di-modelos`) y el de voz Vosk (`~/.vosk`, ~40 MB).
   Para la Zona RA en el ordenador, imprime `marcador_7.png` de forma que el cuadrado negro mida **15 cm** de lado (hace de suelo).
3. **Móvil:** conecta el móvil (depuración USB) y ejecuta el módulo `androidApp` ▶. Necesita el servicio de voz de Google e Internet.
   La primera vez descarga el modelo de gestos de MediaPipe (`gesture_recognizer.task`, ~8 MB).
   La Zona RA necesita un móvil compatible con ARCore («Servicios de Google Play para RA»).
4. **Sin cámara o sin micrófono:** 
   - En Entrenamiento activa «Sin cámara: usar el maniquí» (deslizadores para rodilla y brazos y botones para el gesto).
   - En el Resumen activa «Sin cámara: simular la sonrisa» (deslizador).
   - En la Zona RA del ordenador activa «Sin cámara: imagen de prueba con el marcador».
   - Usa el campo «Orden escrita» para las órdenes de voz.
   No sustituyen al vídeo con cámara y micrófono reales.

## Funcionalidades
La aplicación se compone de 4 pantallas: Inicio → Zona RA → Entrenamiento → Resumen.

- **Inicio:** permisos de cámara y micrófono, elección de rutina (3 ejercicios con objetivo de repeticiones: suave o intensa) y acceso a la Zona RA.
- **Zona RA (cámara trasera):** encuentra el suelo, coloca la esterilla y muestra a qué distancia está el móvil (consejo: demasiado cerca, buena o demasiado lejos).
  Al pulsar «Ir a entrenar» la app explica que apaga la cámara trasera y enciende la frontal.
- **Entrenamiento (cámara frontal):** esqueleto con marcador de encuadre, ejercicio actual, repeticiones/objetivo, cronómetro, estado (color y texto),
  indicador de voz, gesto detectado y ayuda de comandos. Solo cuenta en marcha y con el cuerpo entero a la vista.
  Al llegar al objetivo anuncia el siguiente ejercicio (en pantalla y con voz) y pasa a él a los 3 s, salvo que digas «pausa» (o hagas ✋).
- **Resumen:** repeticiones por ejercicio, tiempo total, últimas órdenes (con su origen) y guardar como favorito, también con una sonrisa.

## Órdenes admitidas
| Acción | Voz (sinónimos) | Gesto | Postura | Cara | Toque |
|---|---|---|---|---|---|
| Empezar / seguir | «empezar», «empieza», «comenzar», «sigue», «seguir», «continúa», «reanuda» | — | Brazos en cruz 2 s (al principio o en pausa) | — | Botón Empezar/Seguir |
| Pausa | «pausa», «pausar», «para», «parar», «detente» | ✋ Palma abierta | Brazos en cruz 2 s (en marcha) | — | Botón Pausa |
| Siguiente ejercicio | «siguiente», «próximo», «salta» | 👍 Pulgar arriba | — | — | Botón Siguiente |
| Terminar | «terminar», «termina», «acabar», «acaba», «finalizar», «finaliza» | — | — | — | Botón Terminar (con confirmación) |
| Ayuda | «ayuda», «ayúdame», «socorro» | — | — | — | Botón Ayuda |
| Favorito (Resumen) | «favorito», «favorita» | — | — | Sonrisa 0,8 s | Botón Guardar como favorito |
| Colocar / quitar (Zona RA) | «colocar», «coloca» / «quitar», «quita» | — | — | — | Toque en el suelo, botones Colocar y Quitar |

- Todas las órdenes entran por un único método, `ControlEntrenamiento.recibir(accion, origen)` (en `commonMain`), con su origen: voz, gesto, postura, cara o toque.
- La misma acción repetida en menos de 1 s se ignora, venga de donde venga.
- Los gestos solo valen con confianza > 60 % y mantenidos 5 imágenes seguidas; para repetirlos hay que bajar la mano.
- Mientras se mantienen los brazos en cruz no se miran los gestos (las manos abiertas de la postura no deben pausar).
- La sonrisa debe superar el 80 % durante 0,8 s; después hay que dejar de sonreír para repetirla. Al llegar al Resumen sonriendo no se guarda sola.
- «Colocar» solo funciona con el suelo encontrado y «quitar» solo con la esterilla colocada.
- Se miran todas las alternativas que devuelve el reconocedor de voz y se usa la primera que contiene una orden.
- Si no hay ninguna orden se muestra «No te he entendido» (en pantalla y en voz alta).
- La app no se obedece a sí misma: ninguna frase que dice contiene una orden (hay un test que lo comprueba).

## Accesibilidad
Estados con color y texto, regiones vivas en el indicador de voz y en el contador de repeticiones, y botones de 56 dp o más.

## Tests
Ejecuta `./gradlew :shared:jvmTest`. Incluyen los de los ejercicios anteriores (órdenes, contador, control, estabilizador de gestos, nombres de gestos,
fases de RA y distancia) más los de integración de `ControlEntrenamiento` (gestos, cara, Zona RA y mapa de órdenes).
