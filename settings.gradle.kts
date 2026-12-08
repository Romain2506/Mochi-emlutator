pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MochiEmulator"

include(":app")
include(":core:common")
include(":core:database")
include(":core:preferences")
include(":core:designsystem")
include(":core:storage")
include(":core:emulator-api")
include(":core:emulator-manager")
include(":core:input")
include(":core:saves")
include(":core:themes")
include(":core:multiplayer")
include(":features:home")
include(":features:library")
include(":features:appearance")
include(":features:settings")
include(":features:player")
include(":features:game-details")
include(":emulation:gambatte")
include(":emulation:mgba")
include(":emulation:melonds")