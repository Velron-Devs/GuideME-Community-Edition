## GuideME Community Edition 27.0.1

The first version for Minecraft 26.1.2, on NeoForge and Fabric. It has everything in the official GuideME for 26.1, and what 22.0.1 added for 1.21.1.

Fabric needs Fabric API 0.145.4 or newer.

### Fixed

These happen in the official GuideME for 26.1:

- NeoForge: the game could crash if something read GuideME's settings before they were loaded.
- Exporting a guide as a website could start before the game had finished loading.
- An exported guide could not be turned into a website if a tag had an attribute without a value, such as `<GameScene interactive>`.
- Asking for the list of fuels never ended.
- In a guide exported as a website, the 3D scenes turned red once they loaded.

These also happen in 22.0.1:

- Long tooltips in a guide went off the screen. They now continue on more lines.
- In a code block with many lines, the last ones broke after every word.
- NeoForge: a section of the settings showed `guideme.configuration.guides` instead of its name.
