# Making patterns

Use the Pattern Grid and set it to processing patterns. The other pattern types never leave the network, so they don't work with the Ritual Assembler.

![Pattern Grid with a pattern for Sands of Vitae](/pictures/pattern-grid.png)

## The easy way

1. Open the Pattern Grid and look up the recipe in JEI. You need the Refined Storage JEI Integration for this. On 1.21.1 you can use EMI too, with the Refined Storage EMI Integration.
2. Press the + button.
3. Check that the items look right.
4. Create the pattern and put it in your Autocrafter.

## By hand

Put every item of the recipe on the left, including the one that goes in the middle of the altar. The order usually doesn't matter, because the assembler looks up the recipe to see what goes where. If it can't find the recipe, the first item goes in the middle.

Put the result on the right. The assembler waits for the first output, so that one has to be the item you want.

To change an amount, click the item.

## One craft per pattern

Don't double your patterns. Most altars can only do one craft at a time, so a pattern with twice the items won't fit. Request more in the Grid instead, and Refined Storage will repeat the pattern for you.

[Goo from Just Dire Things](/mods/just-dire-things) is the big exception. There you want 6 blocks in one pattern.

## Items that aren't used up

Some recipes need an item but don't use it. Add it as an input and leave it out of the outputs. It comes back to your network when the craft is done.

The [Imbuement Chamber](/mods/ars-nouveau#imbuement-chamber) works differently. You place those items on its pedestals yourself and leave them out of the pattern.

## Fluids

Fluids work for [Neo Vitae](/mods/neo-vitae) and [Just Dire Things](/mods/just-dire-things). Everywhere else, a pattern with a fluid is refused.

::: warning Keep your own items off the pedestals
The assembler cleans up the pedestals it used. If you store something there, it can end up in your network.
:::
