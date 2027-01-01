package com.heaper.multiplayer;

import com.heaper.HandicapExtras;
import com.heaper.data.ExtraData;
import com.heaper.network.MultiplayerSettingPayload;
import com.heaper.platform.Services;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class MultiplayerSetting {
    public static final String KEY = "handicap_extras:multiplayer";

    private MultiplayerSetting() {}

    public static boolean enabled(MinecraftServer server) {
        return ExtraData.get(server).multiplayerEnabled();
    }

    public static void onServerStarted(MinecraftServer server) {
        ExtraData data = ExtraData.get(server);
        if (!data.multiplayerDecided()) {
            data.setMultiplayer(server.isDedicatedServer(), true);
            HandicapExtras.LOGGER.info("Multiplayer handicaps start {} in this world", server.isDedicatedServer() ? "on" : "off");
        }
    }

    public static void onPlayerJoin(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        ExtraData data = ExtraData.get(server);
        List<ServerPlayer> online = server.getPlayerList().getPlayers();
        int count = online.contains(player) ? online.size() : online.size() + 1;
        if (data.multiplayerAuto() && !data.multiplayerEnabled() && count >= 2) {
            data.setMultiplayer(true, false);
            HandicapExtras.LOGGER.info("A second player joined: multiplayer handicaps are now on");
            broadcast(server);
        }
        Services.send(player, new MultiplayerSettingPayload(data.multiplayerEnabled()));
    }

    public static void setByPlayer(MinecraftServer server, boolean enabled) {
        ExtraData.get(server).setMultiplayer(enabled, false);
        broadcast(server);
    }

    private static void broadcast(MinecraftServer server) {
        MultiplayerSettingPayload payload = new MultiplayerSettingPayload(ExtraData.get(server).multiplayerEnabled());
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Services.send(p, payload);
        }
    }
}
