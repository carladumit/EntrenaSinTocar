plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Destino Android (AGP 9).
    androidLibrary {
        namespace = "com.carladumit.entrenasintocar.shared"
        compileSdk = 36
        minSdk = 26
    }
    // Destino escritorio (Windows, Linux y macOS).
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.camerax.camera2)      // Tema 6: cámara
            implementation(libs.camerax.lifecycle)
            implementation(libs.camerax.view)
            implementation(libs.mlkit.pose)           // Tema 6: postura en Android
        }
        jvmMain.dependencies {
            implementation(libs.opencv)               // Tema 6: cámara y postura en escritorio
            implementation(libs.vosk)                 // Tema 5: voz en escritorio
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}
