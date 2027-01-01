# Draconic Evolution

For Minecraft <Versions mod="draconicevolution" />

The assembler can do fusion crafting.

## Setup

Build the Fusion Crafting Core with its injectors like you normally would, and link the assembler to the core. Only injectors that point at the core are used. Keep them empty.

You need one injector for each item around the middle, and they have to be good enough for the recipe. If you mix tiers, the assembler fills the best ones first.

## Power

The injectors need a lot of power. You can connect them to your energy system like normal.

If nothing charges them for about 2 seconds, the assembler powers them from your network. It uses FE stored with Refined Types first, then the energy in your Controllers. It never takes the last 25% of the Controller energy.

By default your network gives 100000 FE per tick to all injectors together. Big recipes need up to a billion FE, so store FE with Refined Types for those. A Controller only holds 4,000 FE by default. You can change the speed with `injectorPowerRate` in the [config](/guide/config).

## Patterns

Put all items in one pattern. The assembler knows which one goes in the core and starts the craft for you.

It waits up to <WaitTime mod="draconicevolution" />. If your power is too slow for that, raise `timeoutMultiplier` in the [config](/guide/config).

If you cancel, you get the items back but not the power.

## Upgrading tools and armor

Use fresh gear without enchantments or modules. Otherwise the result can have extra data and won't match your pattern.
