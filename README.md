# EntrenaSinTocar

App de Kotlin Multiplatform para entrenar en casa con el móvil o el ordenador.
Ccuenta sentadillas y zancadas con la cámara, obedece órdenes **habladas**, **posturas** y **toques**, y contesta hablando.
Paquete: `com.carladumit.entrenasintocar`. Un solo `commonMain` para Android y escritorio.

## Intrucciones de ejecucción
1. Android Studio → *File → Open* → esta carpeta. Espera a que Gradle sincronice (la primera vez hace falta Internet).
2. **Ordenador:** ejecuta el módulo desktopApp [hot].
   La primera vez descarga el modelo de postura (`~/.di-modelos`) y el de voz Vosk (`~/.vosk`, ~40 MB).
3. **Móvil:** conecta el móvil (depuración USB) y ejecuta el módulo `androidApp` ▶. Necesita el servicio de voz de Google e Internet.
4. **Sin cámara o sin micrófono:** en Entrenamiento activa «Sin cámara: usar el maniquí» (deslizadores) y usa el campo «Orden escrita».
   No sustituyen al vídeo con cámara y micrófono reales.

## Funcionalidades
La aplicación se compone de 3 pantallas: Inicio (permisos + rutina) → Entrenamiento → Resumen.

En Inicio, la aplicación permite elegir una rutina entre dos opciones, suave o intensa.

En Entrenamiento pulsa el botón Usar comandos por voz, di una orden y espera a que el indicador vuelva a gris para continuar con el entrenamiento por voz.
Para usar la cámara, colócate dentro del encuadre con los brazos en cruz durante 2s y sigue las instrucciones. Alternativamente, en caso de no poder emplear la cámara ni el micrófono, se puede utilizar la aplicación de forma manual con los botones en pantalla.

En Resumen, se muestran los resultados del entrenamiento y el historico de órdenes recibidas.

## Órdenes admitidas
| Acción | Voz (sinónimos) | Postura | Toque |
|---|---|---|---|
| Empezar / seguir | «empezar», «empieza», «comenzar», «sigue», «seguir», «continúa», «reanuda» | Brazos en cruz 2 s (al principio o en pausa) | Botón Empezar/Seguir |
| Pausa | «pausa», «pausar», «para», «parar», «detente» | Brazos en cruz 2 s (en marcha) | Botón Pausa |
| Siguiente ejercicio | «siguiente», «próximo», «salta» | — | Botón Siguiente |
| Terminar | «terminar», «termina», «acabar», «acaba», «finalizar», «finaliza» | — | Botón Terminar (con confirmación) |
| Ayuda | «ayuda», «ayúdame», «socorro» | — | Botón Ayuda |
| Favorito (Resumen) | «favorito», «favorita» | — | Botón Guardar como favorito |

- Se miran todas las alternativas que devuelve el reconocedor y se usa la primera que contiene una orden.
- Si no hay ninguna orden se muestra «No te he entendido» (en pantalla y en voz alta).
- La misma acción repetida en menos de 1s se ignora, venga de donde venga.

