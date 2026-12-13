package com.heaper.neoforge;

import com.heaper.HandicapExtras;
import com.heaper.platform.Services;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HandicapExtras.MOD_ID)
public class HandicapExtrasNeoForge {
    public HandicapExtrasNeoForge(IEventBus modBus) {
        NeoForgePlatform platform = new NeoForgePlatform();
        Services.set(platform);
        NeoForgeEvents.register();
        HandicapExtras.init();
        modBus.addListener(platform::applyRegistrations);
    }
}
