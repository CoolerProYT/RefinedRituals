# The assembler screen

Right-click the assembler to see which altar it uses, what it's crafting and what it's waiting for.

![The Ritual Assembler screen while crafting](/pictures/assembler-screen.png)

- "Show core" draws a trail to the altar, so you know which one it uses.
- "Clear link" removes the link.
- "Cancel craft" stops the craft and sends the items back.

If you cancel here, also cancel the task in the Autocrafting Monitor. Refined Storage doesn't know that the craft was stopped and keeps waiting for the result.

If you have Jade, you can see the same thing by looking at the block.

![Jade showing a running craft](/pictures/jade.png)

## What the messages mean

| Message | What to do |
| --- | --- |
| Waiting for patterns | Nothing. It's ready. |
| Crafting | Nothing. Hover over it to see when it gives up. |
| Needs a core | It can't find an altar. Move it closer or link one. |
| Linked block is not a core | The altar is gone, or something else is there now. Link it again. |
| Disabled in the config | This mod is [turned off](./config#turn-off-a-mod). |
| Pattern doesn't fit | There aren't enough empty pedestals, or the altar has no recipe for this pattern. |
| Needs (an item) | Put that item in your network and the craft goes on. |
| No pickaxe found in network | Your pattern asks for the raw item from goo. [Read more](/mods/just-dire-things#raw-items-instead-of-ore) |
| Needs power, or The orb has no power | Nothing powers the altar, and your network has no energy to spare. [Read more](/mods/powah#power-from-your-network) |
| Low on (an essence) | The forge needs more of that essence. [Read more](/mods/forbidden-arcanus#essences) |
| Collecting items | The craft was stopped and it's picking up the items. |
| Can't return the items | Make room in your network, and check that the Autocrafter is still there. |

## When a craft takes too long

Every altar has a time limit. If the craft isn't done by then, the assembler takes its items back and returns them to your network. You can change the limits with `timeoutMultiplier` in the [config](./config).
