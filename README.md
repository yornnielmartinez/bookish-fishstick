# KubeTV Launcher

Lanzador moderno de **Minecraft: Java Edition** para **Android (móvil/tablet)** y **Android TV / Google TV** (`dev.kubetv.launcher`), construido con **Kotlin**, **Jetpack Compose**, **Material 3** y una arquitectura modular desacoplada sobre el motor **MojoLauncher / MJLauncher** (`MojoLauncher/MojoLauncher`, rama `v3_openjdk`, licencia **LGPL-3.0**).

> **Aviso legal obligatorio:** KubeTV Launcher no está afiliado ni respaldado por Mojang AB ni Microsoft. **Necesitas tu propia cuenta y licencia legítima de *Minecraft: Java Edition*** para descargar y ejecutar el juego. Este repositorio no contiene binarios del juego ni credenciales/secretos.

---

## Arquitectura modular

```text
KubeTVLauncher/
├── .github/workflows/
│   └── build-android-tv.yml          # CI/CD: debug/release APK + firmado opcional + GitHub Releases
├── gradle/
│   └── libs.versions.toml            # Catálogo alineado con Gradle 8.14.5 / AGP 8.11.1 / NDK 29
├── settings.gradle.kts               # Wiring de módulos + submódulos opcionales en vendor/mojo
├── build.gradle.kts
├── gradle.properties
├── NOTICE.md                         # Atribuciones LGPL-3.0 (MojoLauncher / PojavLauncher)
├── app/                              # Shell principal (AndroidManifest Leanback + móvil, MainActivity)
├── core-model/                       # Modelos de dominio + calculadora de perfiles RAM seguros para TV
├── core-designsystem/                # Tokens Material 3 oscuros, FocusableTvCard, SkeletonLoader, motion
├── core-mojo-engine/                 # Encapsulación del motor MojoLauncher (CMake wrapper, rutas, puente)
└── feature-home/                     # Pantalla principal adaptativa (Móvil + Modo Sofá 10-foot UI)
```

---

## Integración del motor MojoLauncher (`vendor/mojo`)

Para enlazar los submódulos reales del motor (`mojort`, `mojoawt`, `mojoexec`, `glfw`, `sdl`/`SDL3` y `NoBlocklist`) sin romper sus rutas internas:

```bash
git submodule add -b v3_openjdk https://github.com/MojoLauncher/MojoLauncher.git vendor/mojo
git submodule update --init --recursive
```

Luego compila activando los submódulos nativos:

```bash
./gradlew :app:assembleFullDebug -Pkubetv.enableNativeSubmodules=true
```

Sin `vendor/mojo`, el proyecto igualmente compila y ejecuta la capa de UI/animaciones (móvil y TV) usando el adaptador seguro de `DefaultMojoEngineBridge`.

---

## Compilar y descargar el APK desde GitHub Actions (sin PC potente)

### 1. Hacer fork del repositorio
1. Pulsa **Fork** en la esquina superior derecha de GitHub.
2. Ve a la pestaña **Actions** de tu fork y habilita los workflows si GitHub te lo solicita.

### 2. Configurar secretos para firma Release (opcional)
Si solo quieres probar el APK **Debug**, no necesitas configurar nada.
Para generar un APK **Release** firmado automáticamente, ve a **Settings → Secrets and variables → Actions → New repository secret** y añade:

| Secret | Descripción |
| --- | --- |
| `KEYSTORE_BASE64` | Tu archivo `.jks` codificado en Base64 (`base64 -w0 mi-keystore.jks`) |
| `KEY_ALIAS` | Alias de la llave dentro del keystore |
| `KEY_STORE_PASSWORD` | Contraseña del keystore |
| `KEY_PASSWORD` | Contraseña de la llave privada |
| `CURSEFORGE_API_KEY` | *(Opcional)* API key si deseas habilitar búsqueda de modpacks CurseForge |

### 3. Ejecutar la compilación y descargar el APK
- **Automático:** cada push a `main`/`develop` o pull request ejecuta `build-android-tv.yml`.
- **Manual:** entra a **Actions → Build Android & Android TV (KubeTV Launcher) → Run workflow**.
- **Publicar release:** crea y sube un tag con prefijo `v`:
  ```bash
  git tag v0.1.0
  git push origin v0.1.0
  ```
- **Descargar el APK:**
  1. Para compilaciones de rama/PR: entra al run en **Actions** → sección **Artifacts** → descarga `kubetv-launcher-apks-*`.
  2. Para versiones con tag `v*`: ve a la pestaña **Releases** de tu repo y descarga el APK junto con `SHA256SUMS.txt`.

### 4. Instalar en Android TV / Google TV
```bash
adb connect <IP_DE_TU_TV>:5555
adb install -r app-full-debug.apk
```
*(También puedes usar "Send Files to TV" o una memoria USB con depuración/orígenes desconocidos habilitados.)*

---

## Checklist de pruebas en emulador / TV real

- [ ] **Leanback Launcher:** el banner horizontal (`tv_banner`) aparece en la pantalla principal de Android TV / Google TV y el icono normal aparece en teléfonos/tablets.
- [ ] **Navegación D-pad / mando:** todas las tarjetas (`FocusableTvCard`) y chips (`QuickActionChip`) son alcanzables con arriba/abajo/izquierda/derecha, muestran halo de foco claro, responden a `DPAD_CENTER` / `Enter` / `ButtonA` y no existen trampas de foco.
- [ ] **Memoria (RAM) y OOM:** en TV boxes de 1.5–2 GB, los perfiles `2560 MB` y `4096 MB` aparecen marcados como no seguros; el launcher respeta la reserva de SO (`safeCapMb`) y mantiene `:game` en proceso aislado para evitar cerrar la UI.
- [ ] **Permisos y Scoped Storage:** `READ_EXTERNAL_STORAGE` y `WRITE_EXTERNAL_STORAGE` están acotados a `maxSdkVersion="28"`; en Android 10–15/TV 12+ usa `getExternalFilesDir()` sin errores de permiso.
- [ ] **Entrada y mandos:** comprobar modo táctil en móvil (con feedback háptico), teclado/ratón USB/Bluetooth y gamepads vía SDL3 cuando `vendor/mojo` está habilitado.
- [ ] **Crash logs:** reproducir un cierre controlado o lanzamiento sin nativos y verificar la ruta `logs/latestlog.txt` y salida de `adb logcat -s KubeTV:V AndroidRuntime:E`.

---

## Licencia
Consulta [NOTICE.md](NOTICE.md). Todo el código derivado o enlazado con **MojoLauncher** permanece sujeto a **GNU LGPL v3.0**.