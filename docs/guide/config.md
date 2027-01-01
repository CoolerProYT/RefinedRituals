# Config

The config file is `config/refinedrituals-server.toml`.

<ConfigTable />

## Turn off a mod

Add the mod id to `disabledMods`:

```toml
disabledMods = ["occultism", "neovitae"]
```

The assembler then ignores every altar from that mod. You can't link them, it won't find them by itself, and it won't take patterns for them. This also counts for altars that a datapack added. A craft that is already running will still finish.

These are the ids of the supported mods:

| Mod | Id |
| --- | --- |
| Mystical Agriculture | `mysticalagriculture` |
| Occultism | `occultism` |
| Neo Vitae | `neovitae` |
| Just Dire Things | `justdirethings` |
| Extended Crafting | `extendedcrafting` |
| Powah | `powah` |
| Forbidden & Arcanus | `forbidden_arcanus` |
| Roots Classic | `rootsclassic` |
| Ars Nouveau | `ars_nouveau` |
| Draconic Evolution | `draconicevolution` |
| Actually Additions | `actuallyadditions` |
| Malum | `malum` |
| Nature's Aura | `naturesaura` |

## Crafts give up too early

Raise `timeoutMultiplier`. With `2`, the assembler waits twice as long for every altar.
