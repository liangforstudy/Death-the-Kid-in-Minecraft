# Death the Kid in Minecraft

A Minecraft Java Edition **1.20.1 Forge** mod that brings Death the Kid from *Soul Eater* into the game: Liz and Patty, Meister Mode skills, the Lines of Sanzu, symmetry-driven combat, and bosses with their own structures.

## Design

- [Design spec](docs/spec.md): every feature, its numbers and how it is tested
- [Roadmap](docs/roadmap.md): build order and progress

## Requirements

- Minecraft 1.20.1 with Forge 47.x (built against 47.4.28)
- [GeckoLib 4](https://modrinth.com/mod/geckolib) for Forge 1.20.1
- [PlayerAnimator](https://modrinth.com/mod/playeranimator) for Forge 1.20.1

## Build

Requirements: a JDK 17 or newer and internet access on the first Gradle run. The build compiles for Java 17 regardless of the installed JDK.

```bash
./gradlew build
```

This builds every target. The jars are written to `versions/<target>/build/libs/` (today the only target is `1.20.1-forge`). GitHub Actions builds every push and pull request and attaches the jar to the run as the `death-the-kid` artifact.

## Development

```bash
./gradlew :1.20.1-forge:runClient   # dev client with the mod loaded
./gradlew :1.20.1-forge:runServer   # dev server
./gradlew :1.20.1-forge:test        # unit tests
./gradlew :1.20.1-forge:runGameTestServer   # in-world GameTests, headless
```

The project uses [Stonecutter](https://stonecutter.kikugie.dev/) so one source tree can build for several Minecraft versions and loaders. Targets are listed in `settings.gradle.kts`; each has its own `versions/<target>/gradle.properties` with the Minecraft, Forge, GeckoLib and PlayerAnimator versions. Shared mod properties live in the root `gradle.properties`. Each target's dev game folder is `run/<target>/`.

## License

MIT, see [LICENSE](LICENSE). Death the Kid and *Soul Eater* belong to their original creators; this is an unofficial fan mod.
