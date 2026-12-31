package com.coolerpromc.refinedrituals.registry;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.ritual.RitualProfile;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class ModRegistries {
    public static final ResourceKey<Registry<RitualProfile>> RITUAL_PROFILE_KEY = ResourceKey.createRegistryKey(RefinedRituals.id("ritual_profile"));
}
