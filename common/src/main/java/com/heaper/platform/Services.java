package com.heaper.platform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class Services {
    private static Platform platform;

    private Services() {}

    public static void set(Platform p) { platform = p; }
    public static Platform platform() { return platform; }

    public static boolean send(ServerPlayer player, CustomPacketPayload payload) {
        if (platform().canSend(player, payload.type())) {
            platform().send(player, payload);
            return true;
        }
        return false;
    }
}
