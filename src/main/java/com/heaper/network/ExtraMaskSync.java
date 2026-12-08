package com.heaper.network;

import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ExtraMaskSync {
    private static final Map<UUID, long[]> LAST = new HashMap<>();

    private ExtraMaskSync() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            HandicapState state = HandicapManager.state();
            if (state == null) {
                return;
            }
            long off = ExtraMask.pack(state.disabled());
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                long mask = ExtraMask.pack(state.get(p.getUUID()));
                long[] last = LAST.get(p.getUUID());
                if (last != null && last[0] == mask && last[1] == off) {
                    continue;
                }
                if (ServerPlayNetworking.canSend(p, ExtraMaskPayload.TYPE)) {
                    ServerPlayNetworking.send(p, new ExtraMaskPayload(mask, off));
                    LAST.put(p.getUUID(), new long[]{mask, off});
                }
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST.remove(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST.clear());
    }
}
