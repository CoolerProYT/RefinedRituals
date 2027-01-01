# Occultism

For Minecraft <Versions mod="occultism" />

Any ritual that gives you an item can be automated.

## Setup

Draw the pentacle and place the bowls yourself. The assembler doesn't build anything. Keep the sacrificial bowls within 8 blocks of the golden bowl, and link the assembler to the golden bowl. Iesnium bowls, dark bowls and chalices work too.

The result drops on the ground and the assembler picks it up. On 26.1.2 it can also go into a Ritual Catcher, and the assembler takes it from there.

## Books of Binding

Every bound book gets a random spirit name. For normal Refined Storage that's a problem, because it thinks every book is a different item. Refined Rituals fixes this, so any bound book of the right type works in your patterns.

You can autocraft the books too. Make a normal crafting pattern with the unbound book and a Dictionary of Spirits, and put it in any Autocrafter. You get the dictionary back.

If you rename a book in an anvil, it counts as a different item again.

## What doesn't work

- Rituals that need a sacrifice
- Rituals where you have to use an item
- Rituals that only summon something

## Slow rituals

Some rituals take a while. The assembler waits <WaitTime mod="occultism" /> before it gives up. If you have a ritual that takes longer, raise `timeoutMultiplier` in the [config](/guide/config).
