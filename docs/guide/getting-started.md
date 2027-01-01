# Getting started

Refined Rituals lets Refined Storage craft things that normally need an altar or a ritual. You request the item in your Grid, and the Ritual Assembler puts everything on the altar and brings the result back.

You need NeoForge and Refined Storage. These are the versions it works with:

<VersionTable />

Most of this wiki is the same for every version. If something is different, the page says so.

You also need at least one of the [supported mods](/mods/), or there won't be an altar to use.

## The two items

The Ritual Assembler does all the work.

<RecipeCard id="ritual_assembler" />

The Ritual Linker tells the assembler which altar to use.

<RecipeCard id="ritual_linker" />

## Set it up

1. Build the altar the way its own mod wants it, with all pedestals and other blocks.
2. Place a Ritual Assembler and put an Autocrafter against it. The front of the Autocrafter has to face the assembler.
3. Click the altar with the Ritual Linker, then click the assembler.
4. Make a [processing pattern](./patterns) for the recipe and put it in the Autocrafter.

Now request the item in your Grid like any other craft.

::: tip You can skip the linker
If the altar is within 8 blocks, the assembler finds it by itself. With the linker it can be up to 24 blocks away.
:::

## Where to place the assembler

The Autocrafter has to face the assembler. A cable between them connects the network, but it won't deliver patterns.

You don't need an Importer or an Interface. The assembler puts the result straight into the network of the Autocrafter.

Cables do connect to the assembler, and the network goes on through it. It uses no energy. Be careful if you keep two networks apart: an assembler that connects to cables of both will join them.

One assembler runs one craft at a time. If you want more speed, build a second altar with its own assembler and Autocrafter, and put the same pattern in both.

If you need more pattern slots, you can chain Autocrafters. Only the last one has to face the assembler.

## Remove a link

Sneak-click the assembler with an empty Ritual Linker, or press "Clear link" on its screen. After that it uses the nearest altar again.
