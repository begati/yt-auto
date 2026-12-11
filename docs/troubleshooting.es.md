# YT Auto: solución de problemas

[English](troubleshooting.md) · [Português (Brasil)](troubleshooting.pt-BR.md) · **Español**

Volver al [README](../README.es.md).

- [YT Auto no aparece en el coche, o el coche muestra solo el reproductor](#yt-auto-no-aparece-en-el-coche-o-el-coche-muestra-solo-el-reproductor)
  - [Por qué pasa](#por-qué-pasa)
  - [Paso 1. Mira el aviso en la app del teléfono](#paso-1-mira-el-aviso-en-la-app-del-teléfono)
  - [Paso 2. Reinstala con KingInstaller (método por defecto)](#paso-2-reinstala-con-kinginstaller-método-por-defecto)
  - [Paso 3. Reinstala con el método Shizuku de KingInstaller](#paso-3-reinstala-con-el-método-shizuku-de-kinginstaller)
  - [Paso 4. Si Shizuku tampoco funciona](#paso-4-si-shizuku-tampoco-funciona)
  - [Paso 5. Activa Fuentes desconocidas en Android Auto](#paso-5-activa-fuentes-desconocidas-en-android-auto)
  - [Paso 6. Revisa el menú de aplicaciones del coche](#paso-6-revisa-el-menú-de-aplicaciones-del-coche)
- [Otros problemas](#otros-problemas)
- [¿Sigue sin funcionar? Abre una issue](#sigue-sin-funcionar-abre-una-issue)

## YT Auto no aparece en el coche, o el coche muestra solo el reproductor

Síntomas:

- YT Auto no está en la lista de apps del coche, ni siquiera en **Personalizar menú de aplicaciones** > **Apps
  ocultas**.
- O el coche muestra solo un reproductor de medios (pestañas como Historial y Suscripciones, sin video), y el teléfono
  dice **"Abre YT Auto desde la lista de apps del coche"**.

### Por qué pasa

Android Auto solo muestra la app completa (la pantalla de video) de las apps que cree que vienen de Play Store. YT
Auto no está en Play Store, así que hay que instalarlo de una forma que registre **Play Store como instalador**. Eso
es lo que hace KingInstaller.

Abrir el `.apk` directamente, instalarlo desde un gestor de archivos o el navegador, o un `adb install` simple
registran el instalador de paquetes del teléfono, y el coche vuelve a mostrar solo el reproductor. **Esto vale
también para cada actualización.**

Sigue los pasos en orden y para en cuanto funcione. Después de cada paso, fuerza la detención de Android Auto (o
reinicia el teléfono) y vuelve a conectar al coche.

### Paso 1. Mira el aviso en la app del teléfono

<img src="help/app-banner.es.jpg" alt="Aviso de YT Auto: YT Auto no quedó registrado como de Play Store" width="360">

Abre **YT Auto** en el teléfono. Si el aviso de arriba aparece en la parte superior, Play Store no quedó registrado
como instalador:

- **"Reinstala con KingInstaller"**: instalaste YT Auto de otra forma. Ve al paso 2.
- **"YT Auto no quedó registrado como de Play Store ... elige otro método (Shizuku o Root)"**: KingInstaller está en
  el teléfono, pero su método por defecto no funcionó en este aparato. Ve al paso 3.

¿Sin aviso? El instalador está bien; ve a los pasos 5 y 6.

### Paso 2. Reinstala con KingInstaller (método por defecto)

1. Descarga el `.apk` más reciente de YT Auto en [Releases](https://github.com/begati/yt-auto/releases) y el `.apk`
   más reciente de KingInstaller en <https://github.com/fcaronte/KingInstaller/releases>.
2. Instala KingInstaller abriendo su APK normalmente (permite "instalar apps desconocidas" para el navegador o el
   gestor de archivos, si lo pide).
3. Abre KingInstaller, toca **Selecciona el APK a instalar** y elige el `.apk` de YT Auto.
4. Deja los métodos (Oppo/Realme/OnePlus, Root, Shizuku) **desactivados**, toca **Instalar como king** y confirma.
5. Mira la línea roja arriba en KingInstaller. Funcionó cuando muestra **"Installed by: com.android.vending"** y el
   "Requested by" es un instalador de paquetes (no `com.android.shell`).
   **"Installed by: com.google.android.packageinstaller"** (o "puede NO ser compatible con AA") significa que este
   método no funciona en tu teléfono: ve al paso 3.

En teléfonos **Oppo, realme y OnePlus**, prueba primero el método **Oppo/Realme/OnePlus** de KingInstaller (actívalo
y luego Instalar como king). En un teléfono con **root**, el método **Root** es el más sencillo (consulta el paso 4).

### Paso 3. Reinstala con el método Shizuku de KingInstaller

[Shizuku](https://shizuku.rikka.app/) permite que KingInstaller instale apps con más permisos, sin root y sin
computadora. Necesita una red Wi-Fi (cualquiera, no hace falta internet) para la **Depuración inalámbrica** de
Android.

En **Xiaomi, Redmi y POCO** (HyperOS, MIUI), este es el paso que funciona: un usuario lo confirmó en un Xiaomi
([#15](https://github.com/begati/yt-auto/issues/15)), y el autor de KingInstaller en un POCO F6 con Android 16. Lo que
lo hizo funcionar, todo en este paso:

1. Activa las dos opciones extra de Xiaomi del 3.2 (**Instalar vía USB** y **Depuración USB (ajustes de
   seguridad)**).
2. Pon el ahorro de batería de Shizuku en **Sin restricciones** (3.2), empareja e inicia Shizuku (3.3).
3. Desinstala YT Auto y reinstálalo con el método Shizuku (3.4).

Si aun así HyperOS impide que Shizuku se inicie, ve al paso 4.

Si activaste Shizuku en KingInstaller y apareció **"Shizuku no se está ejecutando"**, es porque la app Shizuku tiene
que estar instalada e iniciada antes. Eso es lo que hace este paso.

#### 3.1 Instala Shizuku

Descárgalo de [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) o de
<https://github.com/RikkaApps/Shizuku/releases> y ábrelo. Permite sus notificaciones: el emparejamiento se hace desde
una notificación.

<img src="help/shizuku-off.es.jpg" alt="Shizuku no se está ejecutando, con los botones Emparejar e Iniciar" width="300">

#### 3.2 Activa las Opciones para desarrolladores

Toca 7 veces el número de compilación y luego abre las Opciones para desarrolladores. El camino depende de la marca:

| Teléfono | Toca 7 veces | Opciones para desarrolladores |
|---|---|---|
| Xiaomi, Redmi, POCO (HyperOS, MIUI) | Ajustes > Sobre el teléfono > **Versión del SO** (o Versión de MIUI) | Ajustes > Ajustes adicionales > Opciones de desarrollador |
| Samsung (One UI) | Ajustes > Acerca del teléfono > Información de software > **Número de compilación** | Ajustes > Opciones de desarrollador (al final) |
| Pixel, Motorola, Nokia | Ajustes > Información del teléfono > **Número de compilación** | Ajustes > Sistema > Opciones para desarrolladores |
| OnePlus, OPPO, realme (OxygenOS, ColorOS) | Ajustes > Acerca del dispositivo > Versión > **Número de compilación** | Ajustes > Ajustes adicionales (o Ajustes del sistema) > Opciones para desarrolladores |

Los nombres cambian un poco entre versiones; el buscador de Ajustes encuentra "Número de compilación" y "Opciones para
desarrolladores".

En las Opciones para desarrolladores, activa la **Depuración por USB**.

**Solo Xiaomi, Redmi y POCO:** activa también **Instalar vía USB** y **Depuración USB (ajustes de seguridad)**, si
existen (pueden pedir iniciar sesión en una cuenta Mi y tener una SIM en el teléfono). Sin ellas, Android rechaza las
instalaciones hechas por Shizuku. En Ajustes > Apps > Shizuku > Ahorro de batería, elige **Sin
restricciones**, para que HyperOS no cierre Shizuku en segundo plano.

#### 3.3 Empareja e inicia Shizuku

<img src="help/shizuku-pairing.es.jpg" alt="Pasos de emparejamiento de Shizuku, con la notificación buscando el servicio de emparejamiento" width="300" align="right">

1. Conecta el teléfono a una red Wi-Fi.
2. En Shizuku, en **Iniciar vía Depuración inalámbrica**, toca **Emparejar**. Shizuku muestra los pasos y una
   notificación "Buscando servicios de emparejamiento".
3. Toca **Opciones para desarrolladores** en esa pantalla, luego toca el **texto** "Depuración inalámbrica" (no solo
   el interruptor) para abrir su página, y actívala.
4. Toca **Vincular dispositivo con código de sincronización**. Aparece un código de seis dígitos.
5. Sin cerrar esa ventana, baja la barra de notificaciones, abre la notificación de Shizuku, toca **Introducir código
   de emparejamiento** y escribe el código. Shizuku avisa que el emparejamiento funcionó.
6. Vuelve a Shizuku y toca **Iniciar**. En unos segundos aparece **"Shizuku se está ejecutando"**.

El emparejamiento es una sola vez. Cuando el teléfono se reinicia, Shizuku se detiene: Wi-Fi activado, Depuración
inalámbrica activada, Shizuku > **Iniciar** otra vez. Solo tiene que estar en marcha cuando instalas o actualizas YT
Auto.

<br clear="right">

<img src="help/shizuku-on.es.jpg" alt="Shizuku se está ejecutando" width="300">

#### 3.4 Instala YT Auto con Shizuku

<img src="help/king-ready.es.jpg" alt="KingInstaller con el APK de YT Auto seleccionado y el método Shizuku activado" width="300" align="right">

1. **Desinstala YT Auto** (mantén pulsado el icono > Información de la app > Desinstalar). Así se borra el registro de
   instalador antiguo. Tendrás que iniciar sesión de nuevo y rehacer los ajustes.
2. Abre KingInstaller y activa **Shizuku** en Método de instalación. Shizuku pregunta si puede dar acceso a
   KingInstaller: toca **Permitir siempre**.
3. Toca **Selecciona el APK a instalar** y elige el `.apk` de YT Auto.
4. Toca **Instalar como king** y confirma la instalación.
5. Mira la línea roja arriba en KingInstaller: debe decir **"Installed by: com.android.vending"**, y el
   "Requested by" no puede ser `com.android.shell`. En YT Auto, el aviso
   del paso 1 desapareció.

Si **Instalar como king** no hace nada con Shizuku activado (ninguna pantalla de instalación, YT Auto no aparece o la
línea no cambia), este método no funciona en tu teléfono (el autor de KingInstaller lo reporta en Android 13 o más nuevo puro,
con el instalador de paquetes de Google, y en Samsung): ve al paso 4.

<br clear="right">

### Paso 4. Si Shizuku tampoco funciona

En algunos teléfonos, ningún método de KingInstaller sin root registra lo que Android Auto comprueba. Las opciones:

- **Teléfono con root:** en KingInstaller, activa **Root** y toca Instalar como king. En ROMs HyperOS y MIUI que no
  traen el instalador de paquetes de Google, el módulo root [AA-Installer](https://github.com/Forsigh/AA-Installer)
  (Magisk, KernelSU o APatch) lo añade, y las instalaciones pasan a tener el registro que Android Auto comprueba. Con
  LSPosed, el menú de KingInstaller también indica **XLauncher**, un módulo que desbloquea todas las apps en Android
  Auto, sea cual sea el instalador.
- **Sin root:** ve al paso 5 (Fuentes desconocidas en Android Auto). Es la opción que queda sin root.

No uses `adb install -i com.android.vending` desde una computadora: Play Store aparece en "Installed by", pero el shell
(`com.android.shell`) aparece en "Requested by", y Android Auto 14 o más nuevo lo rechaza.

### Paso 5. Activa Fuentes desconocidas en Android Auto

Si ningún método de instalación funciona en tu teléfono (por ejemplo en GrapheneOS), puedes hacer que Android Auto
acepte apps que no vienen de Play Store. Las capturas están en inglés: los ajustes para desarrolladores de Android Auto
casi no están traducidos.

<img src="help/aa-menu.jpg" alt="Ajustes de Android Auto, menú con Developer settings" width="300" align="right">

1. Abre los ajustes de Android Auto en el teléfono (Ajustes > Dispositivos conectados > Android Auto, o busca
   "Android Auto"; en GrapheneOS: Ajustes > Apps > Android Auto).
2. Baja hasta el final y toca unas 10 veces **Versión**, hasta que pregunte si quieres permitir los ajustes de
   desarrollo. Toca **Aceptar**.
3. Toca **⋮** (arriba a la derecha) > **Ajustes para desarrolladores** (Developer settings).
4. Baja y activa **Fuentes desconocidas** (Unknown sources). Activar solo el modo de desarrollador no basta.
5. Reinicia el teléfono y vuelve a conectar al coche.

<br clear="right">

<img src="help/aa-unknown.jpg" alt="Ajustes para desarrolladores de Android Auto con Unknown sources" width="300">

### Paso 6. Revisa el menú de aplicaciones del coche

1. En los ajustes de Android Auto del teléfono, abre **Personalizar menú de aplicaciones** (Customize launcher).
   Recorre toda la lista, incluidas las **Apps ocultas**, y comprueba que **YT Auto** esté marcado.
2. En el coche, abre YT Auto desde la **lista de apps** (el icono de cuadrícula), no desde la tarjeta de medios ni el
   botón de medios.

## Otros problemas

**El teléfono dice "Los videos solo se reproducen en el auto".** Es normal: el teléfono es el control remoto. El video
se reproduce en la pantalla del coche.

**"App no instalada" o "el paquete entra en conflicto con un paquete existente".** El YT Auto instalado está firmado
por otra persona (otro build o un fork). Desinstálalo e instala de nuevo.

**YT Auto aparecía en el coche y desapareció después de una actualización.** La actualización se instaló fuera de
KingInstaller. Reinstala con KingInstaller (paso 2 o 3). Cada actualización tiene que ir por el mismo
camino.

**No aparece la indicación de giro sobre el video.** Necesita acceso a las notificaciones: en los ajustes de la app del
teléfono, activa Navegación en pantalla y permítelo. Google Maps solo publica la notificación del giro cuando la ruta
empieza en el teléfono; una ruta iniciada en la pantalla del coche no muestra giro (Waze funciona de las dos formas).

**No puedo iniciar sesión en el coche.** El inicio de sesión solo funciona en el teléfono (aviso arriba en la app del
teléfono); el coche usa la misma cuenta.

**Una función de YouTube dejó de funcionar.** YT Auto usa el sitio móvil de YouTube, así que un cambio del lado de
YouTube puede romper algo. Actualiza a la [última versión](https://github.com/begati/yt-auto/releases/latest); si
sigue roto, abre una issue.

## ¿Sigue sin funcionar? Abre una issue

[Abre una issue](https://github.com/begati/yt-auto/issues/new/choose) con:

- la versión de YT Auto, y la versión de Android Auto (ajustes de Android Auto > Versión, un número como 15.6.x);
- el modelo del teléfono y la versión de Android;
- cómo instalaste YT Auto, y qué pasos de arriba probaste, con lo que mostró cada uno;
- la línea "Installed by" de KingInstaller, y si el aviso del paso 1 sigue apareciendo;
- capturas del teléfono y una foto de la pantalla del coche.
