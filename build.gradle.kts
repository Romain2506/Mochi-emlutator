// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    id("com.android.application") version "8.7.2" apply false
    id("com.android.library") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
    id("com.google.dagger.hilt.android") version "2.51" apply false
    id("org.owasp.dependencycheck") version "9.0.1" apply false
}

allprojects {
    group = "com.mochi.emulator"
    version = "1.0.0-SNAPSHOT"

    // Apply dependency check to all projects
    apply(plugin = "org.owasp.dependencycheck")

    // Dependency Check configuration (must be after plugin application)
    configure<org.owasp.dependencycheck.gradle.extension.DependencyCheckExtension> {
        formats = listOf("HTML")
        failBuildOnCVSS = 7.0f
        suppressionFiles = listOf("${rootProject.projectDir}/.github/dependency-check-suppressions.xml")
        skipTestGroups = false
        // NVD API configuration - use API key if provided via environment variable
        // NVD API v2 requires an API key for reliable updates
        // Set NVD_API_KEY in GitHub Actions secrets to enable API access
        val nvdApiKey = System.getenv("NVD_API_KEY")
        if (nvdApiKey != null && nvdApiKey.isNotEmpty()) {
            nvd {
                apiKey = nvdApiKey
            }
        }
        // Don't fail build if NVD update fails (e.g., network issues, API limits)
        // The analysis will still run with cached data
        failOnError = false
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory.get().asFile)
}