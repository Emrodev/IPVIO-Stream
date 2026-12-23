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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "IPVIO Stream"
// T-486: the Windows app does not need the Android SDK. `-PdesktopOnly=true` leaves the Android module out, for machines
// without the SDK. The normal build always holds both modules.
if (providers.gradleProperty("desktopOnly").orNull != "true") include(":app")
include(":desktop")
