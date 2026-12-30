# GuideME Community Edition

An unofficial fork of [GuideME](https://github.com/AppliedEnergistics/GuideME), by shartte and Team AppliedEnergistics, not made or supported by them. It exists to bring GuideME to Fabric, for [AE2 Community Edition](https://github.com/Velron-Devs/Applied-Energistics-2-CE/tree/Multi/1.21.1).

It shows guidebooks inside the game: a mod or a modpack writes its guide in Markdown, with 3D scenes, recipes and search. How to write one is in [GuideME's documentation](https://guideme.appliedenergistics.org).

It keeps the official mod's id (`guideme`), packages and API, so mods made for GuideME work with it, and **the two cannot be installed together**.

| Loader | State |
|---|---|
| NeoForge | The official code, split between `common/` and `neoforge/`. It works the same. Players can use the [official GuideME](https://modrinth.com/mod/guideme). |
| Fabric | It has everything the NeoForge version has, also with Sodium. It needs [Fabric API](https://modrinth.com/mod/fabric-api); [Mod Menu](https://modrinth.com/mod/modmenu) opens its settings. |

## Using it in a mod

[Its Maven repository](https://velron-devs.github.io/GuideME-Community-Edition/) has every version, for all Minecraft versions:

```groovy
repositories {
    maven {
        name = 'GuideME Community Edition'
        url = 'https://velron-devs.github.io/GuideME-Community-Edition/'
        content { includeGroup 'io.github.velron-devs' }
    }
}

dependencies {
    // Fabric, with Loom:
    modImplementation 'io.github.velron-devs:guideme-fabric:22.0.1+mc1.21.1'
    // NeoForge:
    implementation 'io.github.velron-devs:guideme-neoforge:22.0.1+mc1.21.1'
    // The shared code of a multiloader mod:
    compileOnly 'io.github.velron-devs:guideme-common:22.0.1+mc1.21.1'
}
```

The version is `<mod_version>+mc<minecraft_version>`. The mod id is `guideme`, as the official one.

## Layout

One branch per Minecraft version (`Multi/1.21.1`), on the [MultiLoader NeoFabric template](https://github.com/ArrivedBog593/MultiLoader-NeoFabric-Template).

| Folder | What goes there |
|---|---|
| `markdown/` | The Markdown parser: plain Java, without Minecraft. |
| `common/` | Nearly everything: what both loaders share. It has no loader on its classpath, so using one fails to compile. `src/testmod` is a small mod with a guide to try things in, `src/sharedTest` the unit tests that run on both loaders. |
| `neoforge/` | Its entry points, events and settings, and what each loader does its own way. The data generators and the unit tests are here too. |
| `fabric/` | The same for Fabric, with mixins for the events that Fabric API does not have. |
| `build-logic/` | The Gradle plugins the modules share. |

`common/` reaches what each loader does its own way through two interfaces, `IPlatformHelper` and `IClientPlatformHelper` (in `guideme.internal.platform.services`), which each loader module implements. For classes that need methods with the loader's own types, such as `RenderContext`, each loader module also has its own version of the interfaces in `common/src/stubs`, which only `common/` compiles against.

A change to `common/`'s `META-INF/accesstransformer.cfg` needs the same change in `guideme.accesswidener`, which is what Fabric reads.

## Building

Gradle runs on Java 25 and compiles for Java 21; it downloads both if they are missing.

- `./gradlew build`: the jars, in `fabric/build/libs` and `neoforge/build/libs`, with the unit tests and the code style check. The mod is the one without `-shadow`, `-sources` or `-javadoc`.
- `./gradlew :fabric:checkServerStart :fabric:checkServerStartMinimum`: starts a real server with the finished Fabric jar, on the newest and the oldest Fabric it accepts.
- `./gradlew spotlessApply`: fixes the code style.
- `./gradlew :fabric:runGuide` or `:neoforge:runGuide`: the game, straight into the test mod's guide; `runClient` and `runServer` start it normally.
- `./gradlew :neoforge:runData`: regenerates `common/src/generated`.
- `./gradlew publishToMavenLocal`: for another mod on this computer to try it. The release workflow puts each version in the `maven` branch. Both as `io.github.velron-devs:guideme-<loader>:<mod_version>+mc<minecraft_version>`.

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
