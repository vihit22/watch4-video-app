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
        // AndroidX, Media3, Wear Compose and the Android Gradle Plugin live here.
        // NOTE: this host (dl.google.com / maven.google.com) must be reachable to build.
        google()
        mavenCentral()
    }
}

rootProject.name = "WearVideo"
include(":app")
