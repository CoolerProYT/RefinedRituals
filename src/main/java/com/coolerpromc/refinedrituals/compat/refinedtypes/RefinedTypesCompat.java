package com.coolerpromc.refinedrituals.compat.refinedtypes;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.ExtractableStorage;
import com.refinedmods.refinedstorage.api.storage.InsertableStorage;
import com.ultramega.refinedtypes.type.energy.EnergyResource;
import com.ultramega.refinedtypes.type.source.SourceResource;

public class RefinedTypesCompat {
    public static long extractEnergy(ExtractableStorage storage, long amount, Actor actor) {
        return storage.extract(EnergyResource.ENERGY_RESOURCE, amount, Action.EXECUTE, actor);
    }

    public static long extractSource(ExtractableStorage storage, long amount, boolean simulate, Actor actor) {
        return storage.extract(SourceResource.SOURCE_RESOURCE, amount, simulate ? Action.SIMULATE : Action.EXECUTE, actor);
    }

    public static void insertSource(InsertableStorage storage, long amount, Actor actor) {
        storage.insert(SourceResource.SOURCE_RESOURCE, amount, Action.EXECUTE, actor);
    }
}
