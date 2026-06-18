plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose) // Kotlin 2.0+ Compose compiler plugin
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
            // Sideloaded app — no shrinking for now (keeps the build simple to reason about).
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation(libs.androidx.core.ktx)

    // --- Media3 (plain ExoPlayer + MediaSession; no Horologist wrapper — CLAUDE.md #1) ---
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)

    // --- Compose ---
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // --- Wear Compose (ready for the on-watch file picker — CLAUDE.md TODO) ---
    implementation(libs.androidx.wear.compose.foundation)
    implementation(libs.androidx.wear.compose.material)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
