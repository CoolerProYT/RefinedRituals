package com.coolerpromc.refinedrituals.compat.neovitae;

public interface AltarBasin {
    int refinedrituals$fill(int amount);

    int refinedrituals$drain(int amount);

    int refinedrituals$getUsedAmount();

    void refinedrituals$pauseOutput(long untilGameTime);
}
