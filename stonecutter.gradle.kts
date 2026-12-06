plugins {
    id("dev.kikugie.stonecutter")
    id("net.neoforged.moddev") version "2.0.141" apply false
}

// The version the shared sources are currently switched to. Commit with this set to the
// vcsVersion in settings.gradle.kts ("Reset active project" task) so diffs stay clean.
stonecutter active "1.20.1-forge"

stonecutter parameters {
    // Lets code check the loader: //? if forge { ... //?}
    constants.match(node.metadata.project.substringAfterLast('-'), "forge", "neoforge", "fabric")
}
