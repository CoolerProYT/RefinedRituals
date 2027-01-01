package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import org.jetbrains.annotations.Nullable;

public class PatternPushHelper {
    private static @Nullable Pattern currentPattern;
    private static @Nullable RitualAssemblerBlockEntity preparedAssembler;

    public static void begin(Pattern pattern) {
        currentPattern = pattern;
    }

    public static void end() {
        setPreparedAssembler(null);
        currentPattern = null;
    }

    public static @Nullable Pattern getCurrentPattern() {
        return currentPattern;
    }

    public static void setPreparedAssembler(@Nullable RitualAssemblerBlockEntity assembler) {
        if (preparedAssembler != null) {
            preparedAssembler.discardPreparedJob();
        }
        preparedAssembler = assembler;
    }
}
