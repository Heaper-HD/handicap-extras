package com.heaper.network;

import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.platform.ExtraEvents;
import com.heaper.platform.Services;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ExtraMaskSync {
    private static final Map<UUID, long[]> LAST = new HashMap<>();

    private ExtraMaskSync() {}

    public static void register() {
        ExtraEvents.SERVER_TICK.register(server -> {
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
                if (Services.send(p, new ExtraMaskPayload(mask, off))) {
                    LAST.put(p.getUUID(), new long[]{mask, off});
                }
            }
        });
        ExtraEvents.PLAYER_DISCONNECT.register((player, _) -> LAST.remove(player.getUUID()));
        ExtraEvents.SERVER_STOPPED.register(_ -> LAST.clear());
    }
}
