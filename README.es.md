# YT Auto

[![Downloads](https://img.shields.io/github/downloads/begati/yt-auto/total)](https://github.com/begati/yt-auto/releases)
[![Stars](https://img.shields.io/github/stars/begati/yt-auto)](https://github.com/begati/yt-auto/stargazers)
[![Release](https://img.shields.io/github/v/release/begati/yt-auto)](https://github.com/begati/yt-auto/releases/latest)
[![License](https://img.shields.io/github/license/begati/yt-auto)](LICENSE)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-buy%20me%20a%20coffee-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/evandrobegati)

[English](README.md) · [Português (Brasil)](README.pt-BR.md) · **Español**

Mira YouTube en la pantalla del coche con Android Auto. YT Auto muestra el sitio móvil de YouTube en la pantalla
del coche, con tu cuenta, suscripciones e historial, y convierte el teléfono en un control remoto.

YT Auto es gratis. Si te resulta útil, puedes [invitarme un café en Ko-fi](https://ko-fi.com/evandrobegati) ☕

> [!WARNING]
> **Ver videos mientras conduces es peligroso y, según el país, puede estar prohibido por ley.**
> Úsalo solo con el coche estacionado, o deja que un pasajero lo controle. **Úsalo bajo tu propio riesgo: el autor
> no se hace responsable** de multas, accidentes, daños ni de ninguna otra consecuencia del uso de esta app.
> Consulta también la [licencia](LICENSE) ("THERE IS NO WARRANTY FOR THE PROGRAM").

| Página principal de YouTube en el coche | Video reproduciéndose en el coche |
|---|---|
| ![Página principal de YouTube en Android Auto](docs/car-home.es.png) | ![Video reproduciéndose en Android Auto](docs/car-video.es.png) |

| App en el teléfono (YouTube + control remoto) | Descargas en el teléfono | Ajustes en el teléfono |
|---|---|---|
| ![YT Auto en el teléfono, con un botón de descarga en cada video](docs/phone-home.es.jpg) | ![Pantalla Descargas en el teléfono, con el espacio usado y el libre](docs/phone-downloads.es.jpg) | ![Ajustes en el teléfono](docs/phone-settings.es.jpg) |

| Próximo giro de Google Maps sobre el video |
|---|
| ![Instrucción de Google Maps dibujada sobre un video en Android Auto](docs/car-turn.png) |

## Funciones

- Página principal, suscripciones, historial y búsqueda de YouTube en el coche (la búsqueda usa el teclado del coche).
- Gestos en la pantalla del coche: doble toque para saltar 10 s, toque en la barra de progreso para ir a ese punto,
  arrastrar hacia un lado para avanzar o retroceder (consulta [En la pantalla del coche](#en-la-pantalla-del-coche)).
- No necesitas cuenta; inicia sesión una vez en el teléfono (opcional) y el coche usa la misma sesión.
- Control desde el teléfono: toca un video en el teléfono y se reproduce en el coche; reproducir/pausar, siguiente,
  barra de progreso, retroceder/avanzar 10 s y ajustes desde la barra del teléfono.
- Compartir al coche: en la app de YouTube (o en cualquier app), Compartir > YT Auto reproduce el enlace en el coche.
- Descargas sin conexión: el botón de descarga junto a cada video en el teléfono, una búsqueda o enlace pegado en la
  pantalla Descargas del teléfono, o Compartir > Descargar en YT Auto guarda el video (hasta 720p) en el teléfono;
  míralo en el coche sin internet desde Ir a > Descargas, la lista de medios o la pantalla sin conexión. "Descargar
  solo con Wi-Fi", en los ajustes del teléfono, no gasta datos móviles.
- Voz: "Ok Google, reproduce <algo> en YT Auto" reproduce el primer resultado de la búsqueda.
- Tarjeta "reproduciendo ahora" de Android Auto (con retroceder/avanzar 10 s) y botones del volante
  (reproducir/pausar, siguiente, anterior).
- Historial, Suscripciones, Ver más tarde, Videos que me gustan y tus listas en el explorador de medios de Android Auto.
- El video llena la pantalla del coche por defecto; la proporción (ajustar / rellenar / estirar) está en los ajustes del
  coche.
- Sincronía labial: si en tu coche el sonido llega después de la imagen, retrasa la imagen de 100 a 500 ms (desactivada
  por defecto).
- Cuando un video termina y no sigue otro, una cuenta de 5 s vuelve a tu página principal.
- Salta los patrocinios con [SponsorBlock](https://sponsor.ajay.app) (solo se envía un prefijo de 4 caracteres del
  hash del id del video).
- Modo solo audio opcional con el coche en movimiento (usa la velocidad del GPS del teléfono; desactivado por defecto).
- Navegación paso a paso sobre el video: mientras Waze o Google Maps navegan, el próximo giro (icono, distancia e
  instrucción) aparece en la esquina superior de la pantalla del coche. Android Auto oculta su tarjeta con YT Auto
  abierto, así que la app lee la instrucción de su notificación. Activado por defecto; necesita acceso a las notificaciones una vez: en los
  ajustes del teléfono, activa Navegación en pantalla y permítelo. Desactívalo en los ajustes del teléfono o del coche.
  Google Maps solo publica esa notificación cuando la ruta empieza en el teléfono: una ruta iniciada en la pantalla del
  coche no muestra el giro (Waze funciona de las dos formas).
- Avisa cuando sale una versión nueva en GitHub.
- Bloquea los anuncios de YouTube (el video empieza sin esperar el anuncio) y oculta los elementos promocionados del feed.
- Ajustes: calidad, velocidad, proporción (ajustar / rellenar / estirar), subtítulos, pantalla completa al abrir,
  página principal, tamaño del texto, navegación en pantalla.
- Retoma el video donde se quedó cuando el coche se vuelve a conectar.
- Idiomas: English, Português (Brasil), Español, Français, Italiano, Deutsch, Polski, Türkçe, Bahasa Indonesia,
  Русский y العربية. La app sigue el idioma del teléfono y usa inglés cuando el idioma no está disponible; en
  Android 13 o posterior, elige otro en Ajustes del teléfono > Apps > YT Auto > Idioma.

## Requisitos

- Android 10 o posterior.
- Android Auto (proyección desde el teléfono) o un coche/radio con Android Auto.
- Una cuenta de YouTube es opcional (necesaria para suscripciones, historial y listas).

## Instalación

YT Auto no está en Play Store (Google no permite apps de video en Android Auto). Android Auto también oculta las apps
que no se instalaron desde Play Store, así que instalar el APK directamente no lo hace aparecer en el coche.
**KingInstaller** lo resuelve: instala el APK como si viniera de Play Store.

### 1. Descarga los archivos

- **YT Auto**: el `.apk` más reciente en la página de [Releases](../../releases) de este repositorio.
- **KingInstaller**: el `.apk` más reciente en <https://github.com/fcaronte/KingInstaller/releases>.

### 2. Instala KingInstaller

Abre el APK de KingInstaller en el teléfono e instálalo (si lo pide, permite "instalar apps desconocidas" para el
navegador o el gestor de archivos).

### 3. Instala YT Auto con KingInstaller

<img src="docs/kinginstaller.es.jpg" alt="KingInstaller: selecciona el APK y luego Instalar como king" width="320" align="right">

1. Abre KingInstaller y toca **Selecciona el APK a instalar** (1). Elige el `.apk` de YT Auto que descargaste.
2. Deja los métodos de instalación (Oppo/Realme/OnePlus, Root, Shizuku) **desactivados**.
3. Toca **Instalar como king** (2) y confirma.

En algunos teléfonos (por ejemplo Pixel o Xiaomi) esta instalación por defecto no basta y el coche muestra solo el
reproductor. En ese caso, consulta la [Solución de problemas](docs/troubleshooting.es.md). En **Xiaomi, Redmi y POCO**,
ve directo al [paso 4 (método Shizuku)](docs/troubleshooting.es.md#paso-4-reinstala-con-el-método-shizuku-de-kinginstaller).

<br clear="right">

### 4. Úsalo

1. Abre **YT Auto** en el teléfono. Para usar tu cuenta de YouTube, toca **Iniciar sesión** en el aviso de arriba
   (opcional; el inicio de sesión solo funciona en el teléfono, y el coche usa la misma cuenta).
2. Conecta el teléfono al coche y abre **YT Auto** desde el menú de Android Auto.

Actualizaciones: instala el APK nuevo con KingInstaller de la misma forma. Se mantienen la sesión y los ajustes.

### En la pantalla del coche

Toca la página como en el teléfono. Un toque también muestra los botones del coche durante unos segundos: atrás, inicio (tu
página principal), reproducir/pausar y búsqueda arriba, **Ir a** (Descargas, Inicio, Suscripciones, Historial, Ver más tarde, Listas) y ajustes al
lado. En un video, el lateral tiene **anterior**, **siguiente** y ajustes: siguiente solo aparece cuando YouTube tiene un video siguiente, y anterior va al
video anterior o, si no lo hay, vuelve al inicio del video. Para moverte dentro del video, usa estos gestos:

- **Toca dos veces** la mitad derecha del video para avanzar 10 s, la mitad izquierda para retroceder 10 s. Repite el
  doble toque para sumar otros 10 s.
- **Toca la barra de progreso** (toca antes el video para mostrar los controles de YouTube) para ir directo a ese punto.
- **Arrastra hacia un lado** sobre el video para avanzar o retroceder: el ancho de la pantalla es el video entero. El
  tiempo de destino aparece mientras arrastras, y el video salta allí cuando sueltas.
- **Arrastra hacia arriba o hacia abajo** para desplazar la página; fuera de un video, **arrastra hacia un lado** para
  desplazar los filtros de arriba del feed.

Los primeros videos muestran estos gestos en un panel durante unos segundos. Los ajustes del coche tienen la fila
**Ir a**, la proporción del video y la fila **Gestos**, que vuelve a explicarlos.

Los botones del volante (reproducir/pausar, siguiente, anterior) y la tarjeta de medios de Android Auto también
controlan el video.

## Solución de problemas

YT Auto que no aparece en el coche, el coche mostrando solo el reproductor, Shizuku, instalación desde una
computadora, Fuentes desconocidas y otros problemas: consulta la **[Solución de problemas](docs/troubleshooting.es.md)**,
con capturas paso a paso.

## Compilar desde el código

Requiere JDK 17 y el Android SDK.

```bash
./gradlew testDebugUnitTest   # pruebas unitarias
./gradlew assembleRelease     # app/build/outputs/apk/release/yt-auto-<version>-release.apk
```

Para probar sin coche ni teléfono, ejecuta `scripts/car-emulator.sh --install`. Abre YT Auto en un emulador Android
proyectado en el [Desktop Head Unit (DHU)](https://developer.android.com/training/cars/testing/dhu). La configuración
inicial está en [docs/emulator.md](docs/emulator.md).

## Cómo funciona

Android Auto solo da una superficie de dibujo a las apps de navegación, así que YT Auto se registra como una y dibuja
un WebView con `m.youtube.com` en la pantalla del coche. Depende del sitio móvil de YouTube, así que un cambio del lado
de YouTube puede romper funciones hasta que la app se actualice.

## Aviso legal

Este es un proyecto no oficial, sin relación con Google, YouTube ni Android Auto ni respaldado por ellos. "YouTube" y
"Android Auto" son marcas comerciales de Google LLC.

## Licencia

[GPL-3.0](LICENSE). Los videos se descargan con [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor), con licencia GPL-3.0, por eso YT Auto también
es GPL-3.0.
