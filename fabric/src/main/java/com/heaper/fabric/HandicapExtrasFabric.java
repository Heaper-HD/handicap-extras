package com.heaper.fabric;

import com.heaper.HandicapExtras;
import com.heaper.platform.Services;
import net.fabricmc.api.ModInitializer;

public class HandicapExtrasFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Services.set(new FabricPlatform());
        FabricEvents.register();
        HandicapExtras.init();
    }
}
