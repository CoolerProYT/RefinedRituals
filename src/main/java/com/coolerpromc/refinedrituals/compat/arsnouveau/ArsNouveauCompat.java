package com.coolerpromc.refinedrituals.compat.arsnouveau;

import com.coolerpromc.refinedrituals.ritual.NetworkAccess;
import com.hollingsworth.arsnouveau.api.source.SourceManager;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile;
import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.hollingsworth.arsnouveau.common.crafting.recipes.ApparatusRecipeInput;
import com.hollingsworth.arsnouveau.common.crafting.recipes.IEnchantingRecipe;
import com.hollingsworth.arsnouveau.api.imbuement_chamber.IImbuementRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ArsNouveauCompat {
    private static final int IMBUEMENT_RANGE = 2;
    private static final int IMBUEMENT_TRANSFER_RATE = 200;

    public static int findApparatusInput(ServerLevel level, BlockPos pos, List<ItemStack> inputs) {
        if (!(level.getBlockEntity(pos) instanceof EnchantingApparatusTile)) {
            return -1;
        }

        for (int i = 0; i < inputs.size(); i++) {
            List<ItemStack> pedestalItems = new ArrayList<>();
            for (int j = 0; j < inputs.size(); j++) {
                int count = inputs.get(j).getCount() - (i == j ? 1 : 0);
                for (int k = 0; k < count; k++) {
                    pedestalItems.add(inputs.get(j).copyWithCount(1));
                }
            }
            if (IEnchantingRecipe.getRecipe(level, new ApparatusRecipeInput(inputs.get(i).copyWithCount(1), pedestalItems, null)) != null) {
                return i;
            }
        }
        return -1;
    }

    public static boolean canImbue(ServerLevel level, BlockPos pos, ItemStack input, ItemStack output) {
        if (!(level.getBlockEntity(pos) instanceof ImbuementTile chamber)) {
            return true;
        }
        if (!chamber.getStack().isEmpty()) {
            return false;
        }

        chamber.stack = input.copyWithCount(1);
        try {
            RecipeHolder<? extends IImbuementRecipe> recipe = chamber.getRecipeNow();
            return recipe != null && ItemStack.isSameItem(recipe.value().assemble(chamber, level.registryAccess()), output);
        } finally {
            chamber.stack = ItemStack.EMPTY;
        }
    }

    public static <T> T withNetworkSource(ServerLevel level, BlockPos pos, NetworkAccess network, Supplier<T> action) {
        if (!(level.getBlockEntity(pos) instanceof EnchantingApparatusTile)) {
            return action.get();
        }

        NetworkSourceProvider provider = new NetworkSourceProvider(pos, network);
        SourceManager.INSTANCE.addInterface(level, provider);
        try {
            return action.get();
        } finally {
            SourceManager.INSTANCE.getSetForLevel(level).remove(provider);
        }
    }

    public static void fillImbuementChamber(ServerLevel level, BlockPos pos, NetworkAccess network) {
        if (!(level.getBlockEntity(pos) instanceof ImbuementTile chamber) || chamber.getStack().isEmpty()) return;

        RecipeHolder<? extends IImbuementRecipe> recipe = chamber.getRecipeNow();
        if (recipe == null) return;

        int cost = recipe.value().getSourceCost(chamber);
        int missingSource = cost - chamber.getSource();
        if (missingSource > 0 && !SourceUtil.hasSourceNearby(pos, level, IMBUEMENT_RANGE, Math.min(IMBUEMENT_TRANSFER_RATE, cost))) {
            int source = (int) network.extractSource(missingSource, false);
            if (source > 0) {
                chamber.addSource(source);
            }
        }
    }

    public static void cancelCraft(ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof EnchantingApparatusTile apparatus && apparatus.isCrafting) {
            apparatus.isCrafting = false;
            apparatus.updateBlock();
        }
    }
}
