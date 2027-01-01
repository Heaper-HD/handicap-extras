package com.heaper.client.fabric;

import com.heaper.client.platform.ExtraClientEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class FabricClientEvents {
    private FabricClientEvents() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ExtraClientEvents::clientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> ExtraClientEvents.clientDisconnect(mc));
    }
}
