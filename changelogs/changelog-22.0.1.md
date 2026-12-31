## GuideME Community Edition 22.0.1

Still has everything in GuideME 21.1.22, and works with the mods made for it.

### Added

- A Fabric version, which needs Fabric API.
- Spanish (Spain and Mexico).

### Fixed

- With a GUI scale of 1 or 3, clicks on the buttons of a guide could be ignored.
- The "Hold [G] to open guide" line flickered when another mod made tooltips for other items at the same time.
- Holding the key opened the guide while the screen was still being drawn. It now waits for the end of the tick.
- In a 3D scene, an annotation with its text on a single line did not show up.
- Horizontal rules had no space above and below them.
- Pictures of 3D scenes in a guide exported as a website showed the back of blocks, which made water look darker than in the game.
- Fabric: the key that opens the guide (G by default) could stop another mod's key, or one of Minecraft's, from working if both used the same one.
- Fabric: with a Fabric API too old for it, the game now says so when it starts. It needs 0.116.0 or newer.

### Added for guide authors

- `<Recipe>`, `<RecipeFor>` and `<RecipesFor>` also show smoking, campfire cooking and stonecutting recipes.
- `<ItemLink fallback="text">` shows that text, and not an error, if the item does not exist.
- `<ItemLink optional>` allows an item without a page. `optional={false}` requires one also for items of other mods.
- Attributes that are true or false can be written without a value: `<GameScene interactive>`.

These need this version: a guide that also has to work with the official GuideME for 1.21.1 cannot use them.
