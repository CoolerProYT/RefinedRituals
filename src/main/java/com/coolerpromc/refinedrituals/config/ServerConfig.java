package com.coolerpromc.refinedrituals.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

public class ServerConfig {
    public static final ServerConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    public final ModConfigSpec.IntValue autoDetectRadius;
    public final ModConfigSpec.IntValue maxLinkDistance;
    public final ModConfigSpec.IntValue pollInterval;
    public final ModConfigSpec.DoubleValue timeoutMultiplier;
    public final ModConfigSpec.IntValue orbPowerRate;
    public final ModConfigSpec.IntValue injectorPowerRate;
    public final ModConfigSpec.IntValue standPowerRate;
    public final ModConfigSpec.ConfigValue<List<? extends String>> disabledMods;

    private ServerConfig(ModConfigSpec.Builder builder) {
        autoDetectRadius = builder.comment("How far (in blocks) an unlinked Ritual Assembler searches for an altar/ritual core.").defineInRange("autoDetectRadius", 8, 1, 16);
        maxLinkDistance = builder.comment("Max distance between a Ritual Assembler and the core it is linked to.").defineInRange("maxLinkDistance", 24, 1, 64);
        pollInterval = builder.comment("Ticks between checks on a running craft.").defineInRange("pollInterval", 5, 1, 40);
        timeoutMultiplier = builder.comment("Multiplier for the timeout of every ritual profile.").defineInRange("timeoutMultiplier", 1.0, 0.1, 100.0);
        orbPowerRate = builder.comment("How much FE per tick a Ritual Assembler gives to a Powah Energizing Orb from the network when no Energizing Rod powers it. 0 turns it off.").defineInRange("orbPowerRate", 1000, 0, 1000000);
        injectorPowerRate = builder.comment("How much FE per tick a Ritual Assembler gives to all Draconic Evolution injectors of a craft together from the network when nothing else powers them. 0 turns it off.").defineInRange("injectorPowerRate", 100000, 0, 100000000);
        standPowerRate = builder.comment("How much FE per tick a Ritual Assembler gives to all Display Stands of an Actually Additions Empowerer together from the network when nothing else powers them. 0 turns it off.").defineInRange("standPowerRate", 1000, 0, 1000000);
        disabledMods = builder.comment("Mod ids whose altars and rituals the Ritual Assembler ignores, for example [\"occultism\", \"neovitae\", \"justdirethings\"]. Crafts that are already running still finish.")
                .defineListAllowEmpty("disabledMods", List.of(), () -> "", value -> value instanceof String modId && ResourceLocation.isValidNamespace(modId));
    }

    static {
        Pair<ServerConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(ServerConfig::new);

        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }
}
