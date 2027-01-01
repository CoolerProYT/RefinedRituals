package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.coolerpromc.refinedrituals.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;

public class RitualProfiles {
    public static Optional<RitualProfile> get(ServerLevel level, ResourceLocation id) {
        for (Holder.Reference<RitualProfile> holder : getProfiles(level)) {
            if (holder.key().location().equals(id)) {
                return Optional.of(holder.value());
            }
        }
        return Optional.empty();
    }

    public static Optional<Match> find(ServerLevel level, BlockState state) {
        return isModDisabled(state) ? Optional.empty() : findMatch(level, state);
    }

    public static boolean isDisabledCore(ServerLevel level, BlockState state) {
        return isModDisabled(state) && findMatch(level, state).isPresent();
    }

    private static boolean isModDisabled(BlockState state) {
        List<? extends String> disabledMods = ServerConfig.CONFIG.disabledMods.get();
        return !disabledMods.isEmpty() && disabledMods.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
    }

    private static Optional<Match> findMatch(ServerLevel level, BlockState state) {
        Match match = null;
        for (Holder.Reference<RitualProfile> holder : getProfiles(level)) {
            RitualProfile profile = holder.value();
            if (profile.core().matchesBlock(state) && (match == null || profile.priority() > match.profile().priority())) {
                match = new Match(holder.key().location(), profile);
            }
        }
        return Optional.ofNullable(match);
    }

    public static Optional<BlockPos> findNearestCore(ServerLevel level, BlockPos center, int radius) {
        BlockPos nearestPos = null;
        double nearestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (pos.equals(center) || !level.isLoaded(pos)) continue;

            BlockState state = level.getBlockState(pos);
            if (state.isAir() || find(level, state).isEmpty()) continue;

            double distance = pos.distSqr(center);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestPos = pos.immutable();
            }
        }
        return Optional.ofNullable(nearestPos);
    }

    private static List<Holder.Reference<RitualProfile>> getProfiles(ServerLevel level) {
        Registry<RitualProfile> registry = level.registryAccess().registryOrThrow(ModRegistries.RITUAL_PROFILE_KEY);
        return registry.holders().toList();
    }

    public record Match(ResourceLocation id, RitualProfile profile) {
    }
}
