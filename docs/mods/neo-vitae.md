# Neo Vitae

For Minecraft <Versions mod="neovitae" />

The assembler can use the Ara Vitae, and it can fill the altar for you.

## Setup

Link the assembler to the Ara Vitae. That's all. The altar has to be the right tier for the recipe.

## Patterns

The altar holds one item, so make one item per pattern. Add the Essentia Vitae as a second input. The + button in JEI does this for you.

JEI shows the cost as EV. 1 EV is 1 mB, so you can read it like this:

| Recipe | In JEI | In your pattern |
| --- | --- | --- |
| Sands of Vitae | 250 EV | 0.25 B |
| Tabula Rasa | 1000 EV | 1 B |
| Weak Blood Orb | 2000 EV | 2 B |
| Apprentice Blood Orb | 5000 EV | 5 B |

The amount in the recipe is always enough, even if the altar is empty.

## How the filling works

The assembler pours the Essentia Vitae straight into the altar, so you don't have to wait for the slow input tank. If a recipe needs more than the altar can hold, it keeps adding more while it crafts. Anything it didn't pour in goes back to your network.

If you cancel, you get the item back and all the Essentia Vitae that wasn't used yet.

You can also leave the fluid out of the pattern and fill the altar yourself. The craft then waits up to <WaitTime mod="neovitae" /> for enough blood.

## What doesn't work

Filling a blood orb in the altar isn't a recipe, so you have to do that by hand.

The Awakened Activation Crystal copies the data of the crystal you put in. If your crystal is bound to you, a pattern made with a plain one probably won't match.
