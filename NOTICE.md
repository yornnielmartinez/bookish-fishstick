# Attribution & Legal Notice — KubeTV Launcher

KubeTV Launcher (`dev.kubetv.launcher`) is an independent UI and Android TV/Google TV adaptation designed to run on top of **MojoLauncher** (`MojoLauncher/MojoLauncher`, branch `v3_openjdk`), which is licensed under the **GNU Lesser General Public License v3.0 (LGPL-3.0)**.

## Upstream Projects & Licenses
- **MojoLauncher** (`https://github.com/MojoLauncher/MojoLauncher`) — GNU LGPL v3.0
  - Submodules referenced by `:core-mojo-engine`: `MojoLauncher/glfw`, `MojoLauncher/mojoexec`, `MojoLauncher/MojoSDL`, `MojoLauncher/NoBlocklist`.
- **PojavLauncher** (`https://github.com/PojavLauncherTeam/PojavLauncher`) — Original foundation referenced by MojoLauncher (LGPL v3.0).

When distributing APKs built with the native MojoLauncher engine attached (`-Pkubetv.enableNativeSubmodules=true`), you must preserve the full LGPL-3.0 license text, copyright notices, and provide access to corresponding modified source code under LGPL-3.0 terms.

## Minecraft Trademark & Ownership Notice
- **KubeTV Launcher is NOT an official Minecraft product, nor is it approved by or associated with Mojang AB or Microsoft.**
- This repository does **not** include, distribute, or bypass Minecraft game binaries, assets, or authentication.
- Every user **must own a legitimate license/account of Minecraft: Java Edition** and sign in using the official Microsoft OAuth authentication flow.
- No OAuth secrets, API keys, or keystores are hardcoded in this repository.
