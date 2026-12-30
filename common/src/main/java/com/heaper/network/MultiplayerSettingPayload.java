package com.heaper.network;

import com.heaper.HandicapExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MultiplayerSettingPayload(boolean enabled) implements CustomPacketPayload {
    public static final Type<MultiplayerSettingPayload> TYPE = new Type<>(HandicapExtras.id("multiplayer_setting"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MultiplayerSettingPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, MultiplayerSettingPayload::enabled, MultiplayerSettingPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
