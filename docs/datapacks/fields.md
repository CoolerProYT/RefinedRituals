# All profile fields

Only `core` is required. Everything else has a default.

Fields with a version next to them only work on that Minecraft version.

| Field | Default | What it does |
| --- | --- | --- |
| `mode` | `altar` | `altar`, or `world_transform` for blocks that change in the world |
| `core` | | The main block |
| `groups` | none | The pedestals |
| `core_input` | first item | Which item goes in the core |
| `activations` | none | How the craft is started |
| `collect` | core and leftovers | Where the result shows up |
| `transform` | | Settings for `world_transform` |
| `timeout` | `1200` | How many ticks to wait before giving up |
| `priority` | `0` | If two profiles fit the same block, the highest one wins |

## Blocks and items

Fields that ask for a block take a block id, a `#tag`, or a list of those. If the block has to be in a certain state, write it like this:

```json
{ "blocks": ["examplemod:altar"], "state": { "active": "true" } }
```

Fields that ask for an item take an item id, a `#tag`, or a list.

## groups

A list of pedestal groups. They are filled in order, before the core.

| Field | Default | What it does |
| --- | --- | --- |
| `blocks` | | Which blocks are pedestals. You always need this one |
| `offsets` | none | Exact positions around the core |
| `radius` | `[3, 1, 3]` | Search this far around the core, as `[x, y, z]`. Only used without `offsets` |
| `fill` | `one_each` | `one_each` puts one item on each empty pedestal, `stack` puts a whole stack |
| `slot` | `-1` | Which slot to use, or `-1` to let the block decide |
| `access` | `handler` | `handler` puts items in like a pipe. `click` right-clicks them in with a fake player |

## core_input

| Field | Default | What it does |
| --- | --- | --- |
| `select` | `first` | How to pick the item, see below |
| `match` | | The item to look for when `select` is `match` |
| `recipe` | | Where to find the recipe when `select` is `recipe` |
| `fallback` | `first` | What to do when no recipe is found |
| `slot` | `-1` | Which slot of the core to use, or `-1` to let the block decide |
| `access` | `handler` | `handler`, `click`, or `menu` for a slot on the block's screen |
| `simulate` | `true` | Set to `false` if the core only takes its item after the pedestals are filled |
| `fluids` | none | Fluid ids or `#tags` that patterns can use |
| `whole_stack` | `false` | Put all of the chosen item in the core, not only one <Versions only="1.21.1" /> |
| `extra_items` | | More items that go in the core, next to the chosen one. Only works with `handler` <Versions only="1.21.1" /> |

`select` can be one of these:

- `first` or `last`: the first or last item of the pattern
- `match`: the item that fits `match`
- `recipe`: look it up in the other mod's recipes
- `all`: everything goes in the core. This only works with `handler`
- `none`: nothing goes in the core
- `refuse`: use this as `fallback` to refuse patterns without a recipe

### recipe

| Field | What it does |
| --- | --- |
| `type` | The recipe type id of the other mod, or the id of a datapack registry |
| `field` | The JSON field with the middle item |
| `result_field` | The JSON field with the result. Write `a.b` if it's inside another field |
| `multiple` | Set to `true` if `field` is a list and all of it goes in the core |

### fluids

The fluid is pumped into the core until the craft is done, and the rest goes back to the network. With `world_transform`, it is placed as source blocks next to the core instead. Each block is 1000 mB. The pattern can have fluid outputs too in that case.

## activations

A list of things to do once the items are in. There are three types.

`{ "type": "redstone" }` gives a redstone signal while the craft runs. The assembler has to be right next to the core for this.

`{ "type": "drop_item" }` drops an item on top of the core. It uses `item`, `source`, the conditions and the `delay` from the table below. <Versions only="1.21.1" />

`{ "type": "use_item" }` right-clicks the core with a fake player:

| Field | Default | What it does |
| --- | --- | --- |
| `item` | | The item to click with |
| `source` | `virtual` | `virtual` is free and never used up. `inputs` takes it from the pattern. `network` takes it from the pattern first, then from the network |
| `click` | `item` | How to click, see below |
| `sneak` | `false` | Sneak while clicking |
| `when_state` | | Only click when the core has these block states |
| `when_data` | | Only click when the core has these data fields |
| `delay` | `0` | Wait this many ticks first |
| `repeat` | `false` | Click again as long as the conditions fit |
| `interval` | `0` | Ticks between those clicks |

For `click` you can use:

- `item`: use the item on the block, like a wand
- `block`: click the block, like opening or starting it
- `place`: click the block, but only with the item in hand
- `full`: a normal right-click that tries both

## collect

| Field | Default | What it does |
| --- | --- | --- |
| `core` | `true` | Take the result from the core |
| `containers` | | Take it from other blocks. Written like one of the `groups` |
| `item_entity_radius` | `0` | Pick up dropped items this far around the core, up to 16 blocks |
| `leftovers` | `true` | Empty the pedestals after the craft |
| `recovery_time` | `60` | How many ticks to look for dropped items after a craft was cancelled. Only used with `item_entity_radius` <Versions only="1.21.1" /> |

## transform

For `world_transform`. The assembler places blocks against the core and collects them when they change.

| Field | Default | What it does |
| --- | --- | --- |
| `faces` | all six | Which sides to use |
| `harvest` | `auto` | `block_item` takes the block, `drops` mines it, `auto` looks at the pattern |
| `tool` | | The tool for mining. It comes from the network and wears down. Leave it out to mine for free |
| `require_core_state` | | Only place blocks when the core has these block states |
