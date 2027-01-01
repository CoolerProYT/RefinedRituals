# Refined Rituals

Refined Rituals is an addon for Refined Storage. It lets your network autocraft things that normally need an
altar or a ritual from another mod.

You need Minecraft 1.21.1 with NeoForge, Refined Storage 2.0.0 or newer, and Java 21. The mod id is `refinedrituals` and the
license is MIT.

## How to use it

There are only two items: the Ritual Assembler and the Ritual Linker.

1. Build the altar the way its own mod wants it.
2. Place a Ritual Assembler and put an Autocrafter against it, with the front of the Autocrafter facing the assembler.
3. Click the altar with the Ritual Linker, then click the assembler. They can be up to 24 blocks apart. If the altar is
   within 8 blocks you can skip this, the assembler finds it by itself.
4. Make a processing pattern for the recipe and put it in the Autocrafter.

That's it. When you request the item, the assembler puts everything on the altar, starts the craft, and sends the result
back to your network. Empty buckets and other leftovers come back too.

You don't need an Importer or an Interface to get the result back. The assembler puts it straight into the network.

Cables connect to the assembler and it passes the network on. It doesn't use any energy. The Autocrafter still has to face
it though, because a cable between them won't deliver patterns. A row of chained Autocrafters works too.

Right-click the assembler to see what it's doing, what it's waiting for, or to cancel a craft. Jade shows the same info. To
remove a link, sneak-click the assembler with an empty linker.

Each assembler does one craft at a time. If a craft takes too long or the altar gets broken, it collects what it can and
puts it back in the network.

## Making patterns

Always use processing patterns. Refined Storage does the other pattern types by itself and never sends them to a block.

Put every item of the recipe in the pattern, including the one that goes in the middle. The order usually doesn't matter,
because the assembler looks up the recipe to see which item goes where. If it can't find the recipe, the first item goes
in the middle.

The assembler waits for the first output in your pattern. If the recipe needs an item but doesn't use it up, add it as an
input and leave it out of the outputs. You'll get it back.

Fluids only work for Neo Vitae and Just Dire Things.

Don't store your own stuff on the pedestals. The assembler cleans up the ones it used, and your items can end up in the
network.

## Supported mods

| Mod | What it can use |
| --- | --- |
| Mystical Agriculture | Infusion Altar, Awakening Altar |
| Occultism | Rituals that make an item |
| Neo Vitae | Ara Vitae |
| Just Dire Things | Goo, tiers 1 to 4 |
| Extended Crafting | Crafting Core with Pedestals |
| Powah | Energizing Orb |
| Forbidden & Arcanus | Hephaestus Forge |
| Roots Classic | Casting Altar |
| Ars Nouveau | Enchanting Apparatus, Imbuement Chamber |
| Draconic Evolution | Fusion Crafting Core |
| Actually Additions | Empowerer |
| Malum | Spirit Altar |
| Nature's Aura | Natural Altar, Offering Table |

All of these are optional.

### Mystical Agriculture

Works with both altars. You don't need redstone, the assembler uses the wand for you.

### Occultism

Build the pentacle and place the bowls yourself, with the sacrificial bowls within 8 blocks of the golden one.

The spirit name on a bound book doesn't matter. Any book of the right type works, and you can autocraft the books too.

Rituals that need a sacrifice, rituals where you have to use an item, and summoning rituals that don't give an item can't
be automated. Some rituals are slow, so the assembler waits up to 10 minutes. If that's not enough, raise
`timeoutMultiplier` in the config.

### Neo Vitae

The altar only holds one item, so make one item per pattern.

Add the Essentia Vitae as a second input and the assembler fills the altar from your network. 1 EV in JEI is 1 mB, so Sands
of Vitae needs 250 mB. The + button in JEI or EMI adds the right amount for you. Big recipes that don't fit in the altar are
fine, it keeps topping up. Whatever it didn't pour in goes back to the network.

If you leave the fluid out, you have to fill the altar yourself. The craft waits up to 5 minutes for it.

Filling blood orbs isn't supported.

### Just Dire Things

Encode only the blocks. The goo has six sides, so 6 blocks in and 6 blocks out is the fastest way to use it. Put some revive
items in your network (sugar for tier 1, nether wart for tier 2 and so on), because goo sometimes dies after a craft.

Fluid recipes work too, but only in whole buckets.

If you want raw ferricore instead of the ore block, use it as the output. The assembler then mines the ore with a pickaxe
from your network, which costs 1 durability per block. It picks the most worn pickaxe first and never touches enchanted,
named or powered ones. The ore drops 3 or 4, so don't ask for more than 3 per block or the craft can get stuck. The other
raw ores work the same way.

### Extended Crafting

This mod doesn't come with combination recipes, your modpack has to add them. Keep the pedestals within 3 blocks of the core
and at the same height. The core needs FE.

### Powah

Make one craft per pattern, with 6 items at most.

You can power the orb with Energizing Rods like normal. If no rod is charging it, the assembler takes the power from your
network instead. It uses FE stored with Refined Types first, then the energy in your Controllers. It always leaves 25% of
the Controller energy alone so your network doesn't shut down.

A Controller only holds 4,000 FE by default, so the orb can't charge faster than you refill your Controllers.

### Forbidden & Arcanus

Keep a Blacksmith Gavel in your network. Each ritual costs it 50 durability, the same as doing it by hand.

When the forge is low on an essence, the assembler refills it from your network, but only as much as the ritual needs. It
uses things like Aureal Bottles, souls and Experience Bottles. For blood you need filled Blood Test Tubes, and you get the
tubes back. It won't use Enchanted Souls or anything enchanted. If you want to protect more items, add them to the
`refinedrituals:not_used_as_essence` item tag.

The forge still needs its floor, the right tier and the enhancers. If you cancel a ritual that's already running, you get the items back
but the essences are gone. Upgrading the forge itself can't be automated.

### Roots Classic

Put the altar items and the incense in the same pattern, the assembler sorts them out. You need one empty Brazier within 4
blocks for each incense, and the standing stones if the ritual asks for them. Don't worry about lighting the braziers.

If you add extra bark to an Engraved Blade, the bonus is saved on the blade. In that case, encode a blade that already has
the same bonus as the output.

Rituals that don't give an item, and the Imbuer ritual, aren't supported.

### Ars Nouveau

For the Enchanting Apparatus, put the pedestals within 3 blocks and a Source Jar within 10. If there isn't enough Source, the
assembler waits for it before it starts. If you cancel, the items come back but the Source is gone. Enchanting and armor
upgrades work too, as long as the output of the pattern is exactly the item you get.

For the Imbuement Chamber, only the item that goes into the chamber belongs in the pattern. Put the other items on pedestals
right next to it yourself. They aren't used up and the assembler leaves them there. Use one chamber for each set of pedestal
items. A Source Jar within 2 blocks makes it a lot faster.

If you store Source in your network with Refined Types, the assembler uses that for both altars and you don't need jars.

### Draconic Evolution

Build the fusion crafting setup as usual and link the core. The assembler only uses injectors that point at the core, best
ones first, and starts the craft for you. If nothing else powers the injectors, your network does, the same way as for Powah.
Big recipes need far more than a Controller holds, so store FE with Refined Types for those.

Use fresh gear for tool and armor upgrades. Enchantments or modules can make the result different from your pattern.

### Actually Additions

Put the four Display Stands exactly 3 blocks from the Empowerer. If nothing else powers them, your network does, the same way
as for Powah.

### Malum

Put Item Pedestals or Item Stands within 4 blocks of the Spirit Altar, one for each extra item. The spirits go in the pattern
too and come from your network.

### Nature's Aura

The Natural Altar holds one item, so make one item per pattern. Catalysts stay on the altar structure and don't go in the
pattern.

For the Offering Table, put the offering and the Spirit of Calling in one pattern. The result falls from the sky, so don't
build anything over the table. The Ritual of the Forest isn't supported.

## Config

The file is `config/refinedrituals-server.toml`.

| Option | Default | What it does |
| --- | --- | --- |
| `autoDetectRadius` | 8 | How far an unlinked assembler looks for an altar |
| `maxLinkDistance` | 24 | How far away a linked altar can be |
| `pollInterval` | 5 | Ticks between checks on a running craft |
| `timeoutMultiplier` | 1.0 | Makes the assembler wait longer or shorter before it gives up |
| `orbPowerRate` | 1000 | FE per tick the network gives to an Energizing Orb, 0 turns it off |
| `injectorPowerRate` | 100000 | FE per tick the network gives to all Draconic Evolution injectors of a craft, 0 turns it off |
| `standPowerRate` | 1000 | FE per tick the network gives to all Display Stands of an Empowerer, 0 turns it off |
| `disabledMods` | empty | Mods the assembler should ignore |

To turn off a mod, add its id: `disabledMods = ["occultism", "neovitae"]`. Crafts that are already running will still
finish.

## Adding more mods with a datapack

Every supported altar is a JSON file, called a ritual profile. You can add your own at
`data/<namespace>/refinedrituals/ritual_profile/<name>.json`. This is the one for Mystical Agriculture's Infusion Altar:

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

The "core" is the main block, usually the altar. Here is what you can set:

- `mode`: `altar` (the default) or `world_transform`, which places blocks next to the core and collects them once they
  change.
- `core`: which block is the core. Use a block id, a `#tag`, a list of those, or
  `{"blocks": [...], "state": {"property": "value"}}`.
- `groups`: the pedestals. They are filled in order, before the core.
  - `blocks`: which blocks count as pedestals, written the same way as `core`.
  - `offsets`: exact positions around the core. Leave it out and use `radius: [x, y, z]` to search an area instead.
  - `fill`: `one_each` puts one item in each empty pedestal, `stack` puts a whole stack.
  - `slot`: which slot to use, or -1 to let the block decide.
  - `access`: `handler` (the default) inserts like a pipe would. `click` uses a fake player, for blocks that only work by
    hand.
- `core_input`: which item goes in the core.
  - `select`: `first`, `last`, `match` (needs an item filter in `match`), `recipe` (needs `recipe`), `all` (everything goes in
    the core), `none`, or `refuse`. `refuse` is meant for `fallback`, it refuses patterns that don't match a recipe.
  - `recipe`: `type` is the recipe type id of the other mod, or the id of a datapack registry. `field` is the JSON field with
    the middle item and `result_field` is the one with the result. Write `a.b` if it's inside another field. Set `multiple`
    to `true` if `field` is a list and all of it goes in the core.
  - `fallback`: what to do when no recipe is found.
  - `slot`: which slot of the core to use.
  - `access`: `handler`, `click` or `menu`. With `menu`, `slot` is a slot on the block's screen. `all` only works with
    `handler`.
  - `simulate`: set this to `false` if the core only takes its item after the pedestals are filled.
  - `fluids`: fluid ids or `#tags` the pattern can use as input. They are pumped into the core until the craft is done, and
    the rest goes back to the network. With `world_transform`, they are placed as source blocks next to the core, 1000 mB
    each, and the pattern can have fluid outputs too.
  - `whole_stack`: set this to `true` to put all of the chosen item in the core, not only one.
  - `extra_items`: more items that go in the core, like the spirits for Malum's altar. Only works with `handler`.
- `activations`: how to start the craft once the items are in.
  - `{"type": "redstone"}` gives a redstone signal while the craft runs. The assembler has to be next to the core for this.
  - `{"type": "drop_item", ...}` drops `item` on top of the core.
  - `{"type": "use_item", ...}` right-clicks the core with a fake player.
    - `item` is what to click with.
    - `source` is where it comes from: `virtual` (free, never used up), `inputs` (from the pattern) or `network` (from the
      pattern first, then from the network).
    - `click` is `item`, `block`, `place` (only with the item, never an empty hand) or `full`. Add `sneak` for a sneak-click.
    - `when_state` and `when_data` only allow the click when the core has certain block states or data.
    - `delay` waits some ticks first. `repeat` clicks again every `interval` ticks.
- `collect`: where the result shows up. Use `core`, `containers` (another group of blocks), `item_entity_radius` (picks up
  dropped items), `leftovers` (empties the pedestals after the craft) and `recovery_time` (how long to look for dropped items
  after a cancel).
- `transform`: only for `world_transform`. It has `faces`, `harvest` (`auto`, `block_item` or `drops`), `require_core_state`
  and `tool`. The tool is taken from the network and loses durability when a block has to be mined. Leave it out to mine
  for free.
- `timeout`: how many ticks to wait before giving up.
- `priority`: if more than one profile fits a block, the highest one wins.

### Items with random data

Refined Storage only accepts an item if all its data matches the pattern. Some mods save random data on their items, like the spirit name
on Occultism's books, and then the craft never finishes.

You can tell it to ignore that data. Add the data component to
`data/refinedrituals/tags/data_component_type/ignored_in_patterns.json`. Occultism's spirit names and miner stats are already
in there.

This changes autocrafting in your whole network, not only the assembler. Don't add data that matters, like what's inside a
backpack. The item you get back can have the data from the pattern instead of its own.

## Building

```
./gradlew build
```

You need JDK 21. The jar will be in `build/libs/`.

Run `./gradlew runClient` to start a test client. It already loads all the supported mods, Refined Types, Cable Tiers
and ExtraStorage. To test another mod, add it to `localRuntime` in `build.gradle`.
