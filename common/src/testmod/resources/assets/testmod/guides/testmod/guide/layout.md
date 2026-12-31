---
navigation:
  title: Layout
---

# Layout

A [link with a long tooltip](./index.md "This tooltip is much wider than the space beside the mouse, so it has to continue on more lines instead of leaving the screen on one of its sides, wherever the link is.") at the start of the line, and at its end [another one](./index.md "This tooltip is much wider than the space beside the mouse, so it has to continue on more lines instead of leaving the screen on one of its sides, wherever the link is.").

Each line of this code stays whole:

```
line 01 of the code, short
line 02 of the code, short
line 03 of the code, short
line 04 of the code, short
line 05 of the code, short
line 06 of the code, short
```

Scenes without buttons don't leave space for them:

<Row>
  <BlockImage id="minecraft:stone" scale="2" />
  <BlockImage id="minecraft:dirt" scale="2" />
  <GameScene zoom="2"><Block id="minecraft:stone" /></GameScene>
  <GameScene zoom="2" interactive><Block id="minecraft:stone" /></GameScene>
  <BlockImage id="minecraft:dirt" scale="2" />
</Row>
