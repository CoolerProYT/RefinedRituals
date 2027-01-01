# Powah

For Minecraft <Versions mod="powah" />

The assembler puts the items in the Energizing Orb and takes the result out. On 26.1.2, Powah only has alpha builds right now.

## Setup

Link the assembler to the orb, not to a rod. You can place Energizing Rods around it like you normally would, but you don't have to.

## Power from your network

If no rod charges the orb for about 2 seconds, the assembler powers it from your network. It uses FE stored with Refined Types first. If there isn't any, it uses the energy in your Controllers.

It never takes the last 25% of the Controller energy, so a big recipe can't shut down your network.

::: tip Slow crafts
A Controller only holds 4,000 FE by default. The orb can't charge faster than you refill your Controllers, so give them a strong power source.
:::

A rod that works always comes first, even a slow one. If you have a Starter Rod and want to use your faster network power, remove the rod.

By default your network gives 1000 FE per tick, the same as a Hardened Rod. You can change that with `orbPowerRate` in the [config](/guide/config).

## Patterns

Make one craft per pattern, with 6 items at most. Two iron and two gold in one pattern won't work, so request more in the Grid instead.

Some recipes need a lot of energy. Nitro Crystals need 20 million FE, and that takes about 17 minutes at the default speed.

If you cancel, you get the items back but not the power that was used.
