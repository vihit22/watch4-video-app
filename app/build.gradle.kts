// REFERENCE ONLY — align plugin/library versions with the Android Studio generated
// project and latest stable. Kotlin 2.0+ requires the Compose compiler Gradle plugin
// (org.jetbrains.kotlin.plugin.compose). The version numbers below are PLACEHOLDERS:
// bump Media3 / Wear Compose / activity-compose / compose-bom to current and let Gradle
// resolution confirm them.

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") // Kotlin 2.0+
}

android {
    namespace = "com.example.wearvideo"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.wearvideo"
        minSdk = 30        // Wear OS 3+
        targetSdk = 34     // keep at 34 — see CLAUDE.md decision #6
        versionCode = 1
        versionName = "0.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    // --- Media3 (use latest stable; bump as needed) ---
    val media3 = "1.4.1"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-session:$media3")
    implementation("androidx.media3:media3-ui:$media3") // optional PlayerView/controls

    // --- Compose / Wear Compose (use latest stable) ---
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    // Wear Compose — add the current versions; alpha pin below is a placeholder:
    implementation("androidx.wear.compose:compose-foundation:1.4.0")
    implementation("androidx.wear.compose:compose-material3:1.0.0-alpha28")
}
