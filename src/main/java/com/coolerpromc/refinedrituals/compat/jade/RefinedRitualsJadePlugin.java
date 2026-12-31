package com.coolerpromc.refinedrituals.compat.jade;

import com.coolerpromc.refinedrituals.block.custom.RitualAssemblerBlock;
import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class RefinedRitualsJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(RitualAssemblerJadeDataProvider.INSTANCE, RitualAssemblerBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(RitualAssemblerJadeProvider.INSTANCE, RitualAssemblerBlock.class);
    }
}
