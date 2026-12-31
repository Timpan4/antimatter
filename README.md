# Antimatter 1.21.1 for NeoForge

A performance mod for Minecraft Java 1.21.1. Version 0.6.3. This branch holds the edition for NeoForge; every Minecraft version and mod loader has a branch of its own, [`main`](https://github.com/vancevoj/antimatter) lists them and has the changelog.

## Use

Put `antimatter-neoforge-1.21.1-0.6.3.jar` in the `mods` folder of a Minecraft 1.21.1 instance with NeoForge 21.1.

It does the work of Sodium, Lithium and a few other performance mods, so it is fastest without them. The game starts with them too and says at every start which ones slow it down; `src/main/java/ee/vance/antimatter/core/Rivals.java` has the full list. Every feature can be turned off in `config/antimatter.properties`.

## Build

JDK 21, then:

```
./gradlew build
```

The first run downloads Gradle, Minecraft and NeoForge. The jar ends up in `build/libs/antimatter-1.21.1-0.6.3.jar`; the released file is the same jar with the loader in its name. `./gradlew test` runs the unit tests alone, `./gradlew runClient` starts the game with the mod.

## Where things are

| Folder | What |
|---|---|
| `src/main` | Antimatter |
| `src/early` | the home screen that is there before the mods are loaded; it becomes the outer jar, the mod lies inside |
| `src/test` | unit tests |
| `gradle.properties` | versions of the mod, Minecraft and NeoForge |

## License

[PolyForm Shield 1.0.0](LICENSE.md): use, change and share it for anything except a competing product.

Required Notice: Copyright 2026 vancevoj (https://antimatter.rip)

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
