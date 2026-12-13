package com.heaper.neoforge.client;

import com.heaper.HandicapExtras;
import com.heaper.client.HandicapExtrasClient;
import com.heaper.client.platform.ClientServices;
import com.heaper.client.platform.ExtraClientEvents;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = HandicapExtras.MOD_ID, dist = Dist.CLIENT)
public class HandicapExtrasNeoForgeClient {
    public HandicapExtrasNeoForgeClient(IEventBus modBus) {
        NeoForgeClientPlatform platform = new NeoForgeClientPlatform();
        ClientServices.set(platform);

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ExtraClientEvents.clientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ExtraClientEvents.clientDisconnect(Minecraft.getInstance()));

        HandicapExtrasClient.init();

        modBus.addListener(platform::applyReceivers);
        modBus.addListener(platform::applyLayers);
    }
}
