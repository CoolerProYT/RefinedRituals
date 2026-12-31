# Add your own altar

Every altar that the assembler can use is a JSON file, called a ritual profile. You can add more of them with a datapack. You don't need to write any code.

The file goes here:

```
data/<your namespace>/refinedrituals/ritual_profile/<name>.json
```

You have to restart the world after you change it. `/reload` is not enough.

## An example

This is the profile for the Infusion Altar from Mystical Agriculture:

```json
{
  "neoforge:conditions": [{ "type": "neoforge:mod_loaded", "modid": "mysticalagriculture" }],
  "core": "mysticalagriculture:infusion_altar",
  "groups": [
    {
      "blocks": "mysticalagriculture:infusion_pedestal",
      "offsets": [[3,0,0],[-3,0,0],[0,0,3],[0,0,-3],[2,0,2],[2,0,-2],[-2,0,2],[-2,0,-2]],
      "fill": "one_each"
    }
  ],
  "core_input": {
    "select": "recipe",
    "recipe": { "type": "mysticalagriculture:infusion", "field": "input", "result_field": "result" },
    "fallback": "first",
    "slot": 0
  },
  "activations": [
    { "type": "use_item", "item": "mysticalagriculture:wand", "source": "virtual", "click": "item", "delay": 2 }
  ],
  "collect": { "core": true, "leftovers": true },
  "timeout": 600
}
```

Here's what it says, from top to bottom:

1. Only load this file if Mystical Agriculture is installed.
2. The core is the Infusion Altar. This is the block you link the assembler to.
3. There are 8 pedestals at these positions around it. Put one item on each.
4. Look at the infusion recipes to see which item goes on the altar. If there's no match, use the first item of the pattern.
5. Wait 2 ticks, then click the altar with a wand. The wand is `virtual`, so nobody needs to own one.
6. Take the result from the altar, and clean up the pedestals.
7. Give up after 600 ticks, which is 30 seconds.

## Make your own

Start with the altar and its pedestals, and get the items to land in the right place first. Then work out how the craft starts. Many altars start by themselves when all items are in, and then you don't need `activations` at all.

If you don't know the exact pedestal positions, use a `radius` instead of `offsets`:

```json
"groups": [{ "blocks": "examplemod:pedestal", "radius": [4, 1, 4] }]
```

When something doesn't work, the [message on the assembler](/guide/assembler#what-the-messages-mean) is a good first hint.

See [all profile fields](./fields) for the full list.
