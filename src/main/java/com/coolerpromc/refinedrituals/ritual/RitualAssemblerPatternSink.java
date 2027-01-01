package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.autocrafting.PlatformPatternProviderExternalPatternSink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public record RitualAssemblerPatternSink(PlatformPatternProviderExternalPatternSink original, ServerLevel level, BlockPos pos, Direction autocrafterSide) implements PlatformPatternProviderExternalPatternSink {
    @Override
    public ExternalPatternSink.Result accept(Collection<ResourceAmount> resources, Action action) {
        RitualAssemblerBlockEntity assembler = getAssembler();
        if (assembler == null) {
            return this.original.accept(resources, action);
        }
        return action == Action.SIMULATE ? assembler.prepareJob(this.level, resources, this.autocrafterSide) : assembler.startPreparedJob(resources, this.autocrafterSide);
    }

    @Override
    public boolean isEmpty() {
        RitualAssemblerBlockEntity assembler = getAssembler();
        return assembler == null ? this.original.isEmpty() : assembler.isIdle();
    }

    private @Nullable RitualAssemblerBlockEntity getAssembler() {
        return this.level.isLoaded(this.pos) && this.level.getBlockEntity(this.pos) instanceof RitualAssemblerBlockEntity assembler ? assembler : null;
    }
}
