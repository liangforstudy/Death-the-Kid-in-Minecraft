// Build for Forge targets (1.20.1). Uses ModDevGradle's Legacy Forge plugin, which also
// remaps dependency mixin refmaps (PlayerAnimator, GeckoLib) for the dev client.
plugins {
    id("net.neoforged.moddev.legacyforge")
}

val mcVersion = project.property("deps.minecraft") as String
val modId = project.property("mod.id") as String

version = "${project.property("mod.version")}-$mcVersion-forge"
group = project.property("mod.group") as String
base.archivesName = modId

// Forge 1.20.1 ships Java 17 to players; 1.20.5 and later need 21.
java.toolchain.languageVersion = JavaLanguageVersion.of(
    if (stonecutter.eval(mcVersion, ">=1.20.5")) 21 else 17
)

repositories {
    // GeckoLib 4 (animated 3D models)
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        name = "GeckoLib"
        content { includeGroupByRegex("software\\.bernie.*"); includeGroup("com.eliotlash.mclib") }
    }
    // PlayerAnimator (player poses and acrobatics)
    maven("https://maven.kosmx.dev/") { name = "KosmX" }
    // CurseForge files as Maven artifacts (test-only dev-client mods below)
    maven("https://cursemaven.com") {
        name = "CurseMaven"
        content { includeGroup("curse.maven") }
    }
    // Local jars in libs/ (gitignored): the Pendulum fork build
    flatDir { dir(rootProject.file("libs")) }
}

dependencies {
    modImplementation("software.bernie.geckolib:geckolib-forge-$mcVersion:${project.property("deps.geckolib")}")
    modImplementation("dev.kosmx.player-anim:player-animation-lib-forge:${project.property("deps.player_anim")}")

    // Test-only: Pendulum, an MCP server inside the dev client (TCP 127.0.0.1:25566) that
    // opencode and Claude Code use to drive the game: clicks, hover with tooltip text, keys,
    // typing, screenshots, inventory and commands. Uses our fork (github.com/liangforstudy/Pendulum),
    // whose input works without window focus and never moves the OS cursor; the jar is built
    // from it into libs/pendulum-<deps.pendulum>.jar. Jupiter and Rhino are its libraries.
    // modRuntimeOnly: loaded by runClient only, never part of the built jar.
    // Only when the jar is present: libs/ is gitignored, so CI and fresh clones build without it.
    val pendulum = project.property("deps.pendulum") as String
    if (rootProject.file("libs/pendulum-$pendulum.jar").exists()) {
        modRuntimeOnly("local:pendulum:$pendulum")
        modRuntimeOnly("curse.maven:jupiter-1072905:${project.property("deps.jupiter_file")}")
        modRuntimeOnly("curse.maven:rhino-416294:${project.property("deps.rhino_file")}")
    }
}

// Unit tests (src/test): game rules that don't need a running world. `./gradlew test`.
// In-world rules are covered by GameTests (src/main/java/.../platform/forge/gametest, `runGameTestServer`).
dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}

legacyForge {
    version = "$mcVersion-${project.property("deps.forge")}"

    runs {
        configureEach {
            // One game folder per target, so worlds and options don't mix between versions.
            gameDirectory = rootProject.file("run/${stonecutter.current.project}")
            systemProperty("forge.logging.markers", "REGISTRIES")
            systemProperty("forge.logging.console.level", "debug")
            systemProperty("forge.enabledGameTestNamespaces", modId)
        }
        register("client") {
            client()
            // A larger window makes screenshots for the agent easier to read.
            programArguments.addAll("--width", "1280", "--height", "720")
        }
        register("server") {
            server()
            programArgument("--nogui")
        }
        // Headless server that runs every @GameTest in the mod, then exits (non-zero on failure).
        register("gameTestServer") {
            type = "gameTestServer"
            gameDirectory = rootProject.file("run/${stonecutter.current.project}-gametest")
        }
        register("data") {
            data()
            gameDirectory = rootProject.file("run-data")
            programArguments.addAll(
                "--mod", modId, "--all",
                "--output", rootProject.file("src/generated/resources/").absolutePath,
                "--existing", rootProject.file("src/main/resources/").absolutePath
            )
        }
    }

    // Unit tests compile against Minecraft too (KidData uses CompoundTag and Mth).
    addModdingDependenciesTo(sourceSets["test"])

    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}

sourceSets["main"].resources.srcDir(rootProject.file("src/generated/resources"))

tasks {
    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
    }

    processResources {
        val props = mapOf(
            "minecraft_version" to mcVersion,
            "minecraft_version_range" to project.property("deps.minecraft_version_range"),
            "forge_version" to project.property("deps.forge"),
            "forge_version_range" to project.property("deps.forge_version_range"),
            "loader_version_range" to project.property("deps.loader_version_range"),
            "pack_format" to project.property("deps.pack_format"),
            "geckolib_version" to project.property("deps.geckolib"),
            "player_anim_range" to project.property("deps.player_anim_range"),
            "mod_id" to modId,
            "mod_name" to project.property("mod.name"),
            "mod_license" to project.property("mod.license"),
            "mod_version" to project.property("mod.version"),
            "mod_authors" to project.property("mod.authors"),
            "mod_description" to project.property("mod.description"),
        )
        inputs.properties(props)
        filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
            expand(props)
        }
    }

    jar {
        manifest.attributes(mapOf(
            "Specification-Title" to modId,
            "Specification-Vendor" to project.property("mod.authors"),
            "Specification-Version" to "1",
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version,
            "Implementation-Vendor" to project.property("mod.authors"),
        ))
        finalizedBy("reobfJar")
    }

    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }
}
