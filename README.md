# GuideME Community Edition

An unofficial fork of [GuideME](https://github.com/AppliedEnergistics/GuideME), by shartte and Team AppliedEnergistics, not made or supported by them. It exists to bring GuideME to Fabric, for [AE2 Community Edition](https://github.com/Velron-Devs/Applied-Energistics-2-CE/tree/NeoFabric/1.21.1).

It shows guidebooks inside the game: a mod or a modpack writes its guide in Markdown, with 3D scenes, recipes and search. How to write one is in [GuideME's documentation](https://guideme.appliedenergistics.org).

It keeps the official mod's id (`guideme`), packages and API, so mods made for GuideME work with it, and **the two cannot be installed together**.

| Loader | State |
|---|---|
| NeoForge | The official code, with only small cleanups. Players can use the [official GuideME](https://modrinth.com/mod/guideme). |
| Fabric | Not started. |

## Layout

One branch per Minecraft version (`NeoFabric/1.21.1`), on the [MultiLoader NeoFabric template](https://github.com/ArrivedBog593/MultiLoader-NeoFabric-Template).

| Folder | What goes there |
|---|---|
| `markdown/` | The Markdown parser: plain Java, without Minecraft. |
| `common/` | What both loaders share. It has no loader on its classpath, so using one fails to compile. For now it only has the textures, texts and other resources. |
| `neoforge/` | The code, until it moves to `common/`. `src/testmod` is a small mod with a guide to try things in. |
| `build-logic/` | The Gradle plugins the modules share. |

## Building

Gradle runs on Java 25 and compiles for Java 21; it downloads both if they are missing.

- `./gradlew build`: the jar, in `neoforge/build/libs`, with the unit tests and the code style check. The mod is the one without `-plain`, `-shadow`, `-sources` or `-javadoc`.
- `./gradlew spotlessApply`: fixes the code style.
- `./gradlew :neoforge:runGuide`: the game, straight into the test mod's guide; `runClient` and `runServer` start it normally.
- `./gradlew :neoforge:runData`: regenerates `common/src/generated`.
- `./gradlew publishToMavenLocal`: for another mod on this computer to use it, as `io.github.velron-devs:guideme-neoforge:<mod_version>+mc<minecraft_version>`.

## Bringing changes from GuideME

This branch starts from GuideME's `1.21.1` branch at commit [`2be5dd6`](https://github.com/AppliedEnergistics/GuideME/commit/2be5dd6), without its Git history, so its changes are cherry-picked instead of merged:

```
git remote add guideme https://github.com/AppliedEnergistics/GuideME.git
git fetch --no-tags guideme 1.21.1
git log --oneline 2be5dd6..guideme/1.21.1
git -c merge.directoryRenames=true cherry-pick -x 2be5dd6..guideme/1.21.1
```

After that, replace `2be5dd6` in this section with the last commit brought. GuideME's build files, `docs/` (its website) and `scene-ts/` are not here: leave them out when they conflict.

## License

[LGPL-3.0](LICENSE), as GuideME, with its Markdown parser under [MIT](markdown/LICENSE). The libraries inside the jar are listed in [NOTICE](common/src/main/resources/NOTICE).

The click sound is by [EminYILDIRIM](https://freesound.org/people/EminYILDIRIM/sounds/536108/), under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
