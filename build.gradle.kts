// Top-level build file. Plugins are declared here (with `apply false`) so their versions
// are resolved once for the whole build, then applied per-module in app/build.gradle.kts.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
