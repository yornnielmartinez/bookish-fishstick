plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val resolvedVersionCode = providers.gradleProperty("kubetv.versionCode")
    .map { it.toIntOrNull() ?: 1 }
    .orElse(1)
    .get()

val resolvedVersionName = providers.gradleProperty("kubetv.versionName")
    .orElse("0.1.0-dev")
    .get()

val keystorePath = System.getenv("KEYSTORE_PATH")
val hasReleaseSigning = !keystorePath.isNullOrBlank() &&
    file(keystorePath).exists() &&
    !System.getenv("KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("KEY_STORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("KEY_PASSWORD").isNullOrBlank()

android {
    namespace = "dev.kubetv.launcher"
    compileSdk = 36
    ndkVersion = libs.versions.ndk.get()

    defaultConfig {
        applicationId = "dev.kubetv.launcher"
        minSdk = 21
        targetSdk = 36
        versionCode = resolvedVersionCode
        versionName = resolvedVersionName
        multiDexEnabled = false

        val curseforgeKey = System.getenv("CURSEFORGE_API_KEY").orEmpty()
        resValue("string", "curseforge_api_key", curseforgeKey)
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = System.getenv("KEY_STORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    flavorDimensions += listOf("runtime")

    productFlavors {
        create("full") {
            dimension = "runtime"
        }
        create("noruntime") {
            dimension = "runtime"
            versionNameSuffix = "-noruntime"
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
            isShrinkResources = false
            resValue("string", "storage_provider_authorities", "dev.kubetv.launcher.scoped.gamefolder.debug")
        }
        release {
            // Keep minifyEnabled=false to match MojoLauncher's requirement for java.awt / JNI reflection safety
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            resValue("string", "storage_provider_authorities", "dev.kubetv.launcher.scoped.gamefolder")
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/LICENSE*",
            )
        }
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    implementation(project(":core-model"))
    implementation(project(":core-designsystem"))
    implementation(project(":core-mojo-engine"))
    implementation(project(":feature-home"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.tv.foundation)
    implementation(libs.androidx.tv.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
