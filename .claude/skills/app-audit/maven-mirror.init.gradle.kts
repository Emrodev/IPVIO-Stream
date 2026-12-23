// Asks Google's mirror of Maven Central first (the same one docs/redesign/tools/shots.sh uses). Maven Central answers
// cloud containers with 429 "Too Many Requests", and Gradle then reports a plugin as "not found".
// For the build container only: copy it to ~/.gradle/init.d/. The build files of the project stay as they are.
val mirror = "https://maven-central.storage-download.googleapis.com/maven2"

beforeSettings {
    pluginManagement.repositories.maven(mirror)
    pluginManagement.repositories.gradlePluginPortal()
    dependencyResolutionManagement.repositories.maven(mirror)
}
