# Actually Additions

For Minecraft <Versions mod="actuallyadditions" />

The assembler can use the Empowerer.

## Setup

Place four Display Stands around the Empowerer, each exactly 3 blocks away. Link the assembler to the Empowerer. Keep the stands empty.

## Power

Every stand needs power. If nothing charges them for about 2 seconds, the assembler powers them from your network. It uses FE stored with Refined Types first, then the energy in your Controllers. It only gives what the recipe needs, and it never takes the last 25% of the Controller energy.

By default your network gives 1000 FE per tick to all stands together. You can change that with `standPowerRate` in the [config](/guide/config).

## Patterns

Put all five items in one pattern. The assembler knows which one goes in the middle.

## What doesn't work

The Atomic Reconstructor isn't supported.
