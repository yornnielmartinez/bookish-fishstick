# KubeTV Launcher

Lanzador moderno para **Android (móvil/tablet)** y **Android TV / Google TV** (`dev.kubetv.launcher`) diseñado para **Luanti (antes Minetest)** — un juego y motor voxel **real, gratuito, de código abierto y 100% local/offline**, sin cuentas ni licencias de pago.

> **Aviso legal:** KubeTV Launcher no está afiliado ni respaldado por Mojang AB ni Microsoft y **no** incluye ni elude la autenticación de *Minecraft*. Los perfiles locales están destinados exclusivamente a **Luanti** (`net.minetest.minetest`, licencia LGPL-2.1+).

## ¿Qué incluye `v0.2.0`?
- **Detección real de Luanti (`net.minetest.minetest`)** vía `PackageManager` (con visibilidad `<queries>` para Android 11+ / TV 12+).
- **Descarga oficial automática según CPU (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`)** directamente desde los releases oficiales de [luanti-org/luanti `5.18.1`](https://github.com/luanti-org/luanti/releases/tag/5.18.1) con barra de progreso en tiempo real.
- **Instalador integrado vía `FileProvider` + `REQUEST_INSTALL_PACKAGES`** (abre el instalador oficial de Android).
- **Lanzamiento directo del juego real** desde Android TV / Google TV (con `LEANBACK_LAUNCHER` y banner `tv_banner.png`, algo que el APK oficial de Luanti no incluye).
- **Perfiles locales persistentes** (crear, cambiar y eliminar nombres de jugador offline guardados en el dispositivo).
- **Catálogo rápido de juegos gratis de ContentDB:** `Minetest Game`, `Mineclonia`, `VoxeLibre` y explorador completo.
- **UI adaptativa Modo Sofá (10-foot UI):** navegación D-pad/mando con foco luminoso a 60/120 fps, icono 3D adaptativo y banner horizontal de alta resolución en todas las densidades.

## Descargas directas
- **KubeTV Launcher (`v0.2.0`):** disponible en la pestaña [Releases](https://github.com/yornnielmartinez/bookish-fishstick/releases) de este repositorio.
- **Luanti `5.18.1` oficial (también descargable desde dentro de KubeTV):**
  - `arm64-v8a` (teléfonos modernos / TV boxes 64 bits): https://github.com/luanti-org/luanti/releases/download/5.18.1/luanti-5.18.1-arm64-v8a.apk
  - `armeabi-v7a` (TV boxes 32 bits): https://github.com/luanti-org/luanti/releases/download/5.18.1/luanti-5.18.1-armeabi-v7a.apk
  - `x86_64` (emuladores): https://github.com/luanti-org/luanti/releases/download/5.18.1/luanti-5.18.1-x86_64.apk

## Compilar en local o GitHub Actions
```bash
./gradlew :app:assembleFullDebug
```
O empuja un tag `v*` para que `.github/workflows/build-android-tv.yml` genere y publique los APKs (`Debug` y `Release`) automáticamente en **GitHub Releases**.

## Licencia
Consulta [NOTICE.md](NOTICE.md).