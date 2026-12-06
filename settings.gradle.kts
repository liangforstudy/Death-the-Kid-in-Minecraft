pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie" }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
    id("dev.kikugie.stonecutter") version "0.7"
}

// One Gradle project per Minecraft version + loader, all built from the shared src/.
// Each target has its own versions/<name>/gradle.properties and uses build.<loader>.gradle.kts.
// To add a target: add it here, create versions/<name>/gradle.properties, and (for a new
// loader) a build.<loader>.gradle.kts. Version-specific code goes in Stonecutter comments,
// e.g. //? if >=1.21 { ... //?} else { ... //?}
stonecutter {
    create(rootProject) {
        fun match(version: String, vararg loaders: String) = loaders
            .forEach { vers("$version-$it", version).buildscript = "build.$it.gradle.kts" }

        match("1.20.1", "forge")

        vcsVersion = "1.20.1-forge"
    }
}

rootProject.name = "death-the-kid"
