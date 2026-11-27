# Pelis Juanitas Kids

Aplicación Android (Kotlin) que muestra el sitio Pelis Juanitas dentro de un
WebView controlado, pensada para una tablet Lenovo con Android 16 usada por una
niña de 10 años. Sin barra de direcciones, sin navegación web general, con
allowlist de dominios y bloqueo de pop-ups/descargas.

## Requisitos

- Fedora Linux (o cualquier Linux con JDK 17).
- JDK 17 (Temurin recomendado).
- Android SDK con `platforms;android-36` y `build-tools;36.0.0`.
- Gradle 8.12 (incluido vía wrapper).

## Preparar el entorno (Fedora)

1. Instalar JDK 17 (ejemplo con Temurin, en espacio de usuario):
   ```bash
   mkdir -p ~/.local/opt
   cd /tmp
   wget https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.13%2B11/OpenJDK17U-jdk_x64_linux_hotspot_17.0.13_11.tar.gz
   tar -xzf OpenJDK17U-jdk_x64_linux_hotspot_17.0.13_11.tar.gz -C ~/.local/opt
   mv ~/.local/opt/jdk-17* ~/.local/opt/jdk17
   ```
2. Instalar Android SDK (command-line tools):
   ```bash
   mkdir -p ~/Android/Sdk/cmdline-tools
   cd /tmp
   wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
   unzip commandlinetools-linux-11076708_latest.zip -d ~/Android/Sdk/cmdline-tools
   mv ~/Android/Sdk/cmdline-tools/cmdline-tools ~/Android/Sdk/cmdline-tools/latest
   ```
3. Aceptar licencias e instalar componentes:
   ```bash
   export JAVA_HOME=~/.local/opt/jdk17
   export ANDROID_HOME=~/Android/Sdk
   export PATH=$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH
   yes | sdkmanager --licenses
   sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
   ```
4. Variables de entorno (agregar a `~/.bashrc`):
   ```bash
   export JAVA_HOME=$HOME/.local/opt/jdk17
   export ANDROID_HOME=$HOME/Android/Sdk
   export PATH=$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH
   ```
5. Crear `local.properties` en la raíz del proyecto:
   ```properties
   sdk.dir=/home/<usuario>/Android/Sdk
   ```

## Compilar

```bash
cd /path/to/PelisJuanitasKids
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Ejecutar tests

```bash
./gradlew test
```

Los tests unitarios cubren la validación de URLs/dominios (`NavigationPolicy`).

## Instalar en la tablet Lenovo

1. Habilitar "Opciones de desarrollador" y "Depuración USB" en la tablet.
2. Conectar por USB y verificar: `adb devices`.
3. Instalar: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
4. Abrir "Pelis Juanitas Kids" y verificar que carga el sitio.

### Autorizar desde Family Link

La app se comporta como una app Android normal: aparece en la lista de apps
administrables por Family Link. No inicia servicios persistentes ni evita límites.
Para autorizarla, el adulto debe agregarla desde la cuenta parental de Family Link
siguiendo el flujo estándar de Google.

## Actualizar y volver a compilar

1. Editar la URL inicial en `MainActivity.kt` (`INITIAL_URL`) si cambia.
2. Editar la allowlist en `NavigationPolicy.kt` (`ALLOWED_HOSTS`).
3. `./gradlew clean assembleDebug`.
4. Reinstalar con `adb install -r ...`.

## Seguridad

- Allowlist deny-by-default de hosts exactos (sin auto-permitir subdominios).
- Solo HTTPS. Sin `addJavascriptInterface`.
- Acceso a archivos locales, contenido mixto y acceso universal deshabilitados.
- Pop-ups, nuevas ventanas y descargas bloqueadas.
- Sin permisos de cámara, micrófono, ubicación, contactos ni almacenamiento.
- Sin telemetría.

Ver `docs/allowed-domains.md` para el informe de dominios autorizados y
`docs/limitations.md` para limitaciones conocidas.