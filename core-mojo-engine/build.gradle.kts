plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
}

val enableNativeSubmodules = providers.gradleProperty("kubetv.enableNativeSubmodules")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)
    .get()

android {
    namespace = "dev.kubetv.core.engine"
    compileSdk = 36
    ndkVersion = libs.versions.ndk.get()

    defaultConfig {
        minSdk = 21
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField(
            "boolean",
            "NATIVE_SUBMODULES_ENABLED",
            enableNativeSubmodules.toString(),
        )
        buildConfigField(
            "String",
            "UPSTREAM_ENGINE_REF",
            "\"MojoLauncher/MojoLauncher@v3_openjdk\"",
        )

        if (enableNativeSubmodules) {
            externalNativeBuild {
                cmake {
                    cppFlags += listOf("-std=c++17", "-O2")
                    arguments += listOf("-DANDROID_STL=c++_shared")
                }
            }
            ndk {
                abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
            }
        }
    }

    if (enableNativeSubmodules && file("../vendor/mojo/app_mojo/src/main/jni/CMakeLists.txt").exists()) {
        externalNativeBuild {
            cmake {
                path = file("src/main/jni/CMakeLists.txt")
                version = libs.versions.cmake.get()
            }
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    api(project(":core-model"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.org.tukaani.xz)
    implementation(libs.htmlcleaner)

    if (enableNativeSubmodules) {
        implementation(libs.mojo.alsoft)
        if (findProject(":mojo:glfw:jni_bindings") != null) {
            implementation(project(":mojo:glfw:jni_bindings"))
        }
        if (findProject(":mojo:sdl:jni_bindings") != null) {
            implementation(project(":mojo:sdl:jni_bindings"))
        }
        if (findProject(":mojo:NoBlocklist") != null) {
            implementation(project(":mojo:NoBlocklist"))
        }
    }

    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))
    testImplementation(libs.junit)
}
