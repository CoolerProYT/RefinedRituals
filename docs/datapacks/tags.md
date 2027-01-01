# Tags

There are two tags you can change with a datapack.

## Items with random data

Refined Storage only accepts an item if all its data is the same as in the pattern. Some mods save random data on their items, like the spirit name on a bound book from Occultism. The craft then never finishes, because Refined Storage waits for an item with exactly the same name.

You can tell it to ignore that data. Add the data component to this file:

```
data/refinedrituals/tags/data_component_type/ignored_in_patterns.json
```

```json
{
  "values": [
    { "id": "examplemod:random_name", "required": false }
  ]
}
```

Occultism's spirit names and miner stats are already in there.

::: warning
This changes autocrafting in your whole network, not only the Ritual Assembler. Only add data that doesn't matter. If you add something like the contents of a backpack, items can be lost, because the item you get back can have the data from the pattern.
:::

## Items that aren't used as essence

The assembler puts items in the Hephaestus Forge when it's low on an essence. It never uses the items in this tag:

```
data/refinedrituals/tags/item/not_used_as_essence.json
```

Ecto Blasters and Enchanted Souls are in it by default. On 1.21.1 there are no Ecto Blasters, and enchanted items are never used. To protect another item, add it:

```json
{
  "values": ["forbidden_arcanus:aureal_tank"]
}
```

To allow the default ones again, set `"replace": true` and write your own list.
