pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "KubeTVLauncher"

include(":app")
include(":core-model")
include(":core-designsystem")
include(":core-mojo-engine")
include(":feature-home")

// -----------------------------------------------------------------------------
// Upstream MojoLauncher engine modules (mounted via git submodules under vendor/mojo)
// Enable by running:
//   git submodule update --init --recursive
// and setting -Pkubetv.enableNativeSubmodules=true (or in gradle.properties).
// -----------------------------------------------------------------------------
val enableNativeSubmodules = providers.gradleProperty("kubetv.enableNativeSubmodules")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)
    .get()

if (enableNativeSubmodules && file("vendor/mojo/settings.gradle").exists()) {
    listOf(
        ":mojo:glfw:jni_bindings" to "vendor/mojo/glfw/jni_bindings",
        ":mojo:mojoexec:jni_bindings" to "vendor/mojo/mojoexec/jni_bindings",
        ":mojo:sdl:jni_bindings" to "vendor/mojo/sdl/jni_bindings",
        ":mojo:NoBlocklist" to "vendor/mojo/NoBlocklist",
        ":mojo:forge_installer" to "vendor/mojo/forge_installer",
    ).forEach { (projectPath, projectDir) ->
        if (file(projectDir).exists()) {
            include(projectPath)
            project(projectPath).projectDir = file(projectDir)
        }
    }
}
