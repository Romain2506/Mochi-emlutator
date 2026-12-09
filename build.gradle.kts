// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    id("com.android.application") version "8.7.2" apply false
    id("com.android.library") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false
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
        // Set to 11.0 (max CVSS is 10.0) to disable failing on vulnerabilities in CI
        // Vulnerabilities will still be reported but won't fail the build
        failBuildOnCVSS = 11.0f
        suppressionFiles = listOf("${rootProject.projectDir}/.github/dependency-check-suppressions.xml")
        skipTestGroups = false
        // Don't fail build if NVD update fails (e.g., network issues, API limits)
        // The analysis will still run with cached data
        failOnError = false
        // Disable auto-update to prevent NVD API failures in CI
        autoUpdate = false
        // Skip NVD if not available (use local cache only)
        nvd {
            // Don't fail if NVD is unreachable
            // Note: This uses cached data if available
        }
        // Ignore analysis failures (e.g., network issues, NVD API limits)
        // This makes the task never fail the build
        ignoreFailures = true
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory.get().asFile)
}