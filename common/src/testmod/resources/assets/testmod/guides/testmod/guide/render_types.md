---
navigation:
  title: Fluids and Render Types
  icon: minecraft:water_bucket
---

# Fluids and Render Types

Fluids: still and flowing water, water behind glass, lava, and a waterlogged slab.

<GameScene zoom={4} interactive={true}>
  <Block id="minecraft:water" />
  <Block id="minecraft:water" x="1" p:level="3" />
  <Block id="minecraft:glass" x="2" />
  <Block id="minecraft:lava" x="3" />
  <Block id="minecraft:oak_slab" x="4" p:waterlogged="true" />
</GameScene>

One block for each way of being drawn: solid, cutout, translucent, animated and as a block entity.

<GameScene zoom={4} interactive={true}>
  <Block id="minecraft:stone" />
  <Block id="minecraft:grass_block" x="1" />
  <Block id="minecraft:oak_leaves" x="2" />
  <Block id="minecraft:red_stained_glass" x="3" />
  <Block id="minecraft:sea_lantern" x="4" />
  <Block id="minecraft:chest" x="5" p:facing="south" />
</GameScene>
