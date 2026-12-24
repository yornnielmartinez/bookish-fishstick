# Attribution & Legal Notice — KubeTV Launcher

KubeTV Launcher (`dev.kubetv.launcher`) is an Android and Android TV / Google TV launcher built with Kotlin, Jetpack Compose, and Material 3.

## Open-Source Engines & Projects Referenced
- **Luanti (formerly Minetest)** (`https://github.com/luanti-org/luanti`, v5.18.1)
  - Engine code: **GNU Lesser General Public License v2.1 or later (LGPL-2.1+)**.
  - Main textures/sounds: **CC BY-SA 3.0**.
  - KubeTV Launcher does not modify or repackage Luanti binaries; it detects `net.minetest.minetest`, downloads the official ABI-matched APK directly from Luanti's official GitHub Releases, invokes Android's system package installer, and launches the game directly for 100% free local/offline play.
- **MojoLauncher** (`https://github.com/MojoLauncher/MojoLauncher`, branch `v3_openjdk`) — GNU LGPL v3.0 (referenced in the modular `:core-mojo-engine` package structure).

## Trademark & Ownership Notice
- **KubeTV Launcher is NOT an official Minecraft product, nor is it approved by or associated with Mojang AB or Microsoft.**
- KubeTV Launcher does **not** include, distribute, or bypass Minecraft game files, assets, or authentication.
- Local/offline profiles in KubeTV Launcher are exclusively for **Luanti (Minetest)**, which is free and open source.
