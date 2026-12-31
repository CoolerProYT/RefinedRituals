package com.coolerpromc.refinedrituals.compat.refinedtypes;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.ExtractableStorage;
import com.ultramega.refinedtypes.type.energy.EnergyResource;

public class RefinedTypesCompat {
    public static long extractEnergy(ExtractableStorage storage, long amount, Actor actor) {
        return storage.extract(EnergyResource.ENERGY_RESOURCE, amount, Action.EXECUTE, actor);
    }
}
