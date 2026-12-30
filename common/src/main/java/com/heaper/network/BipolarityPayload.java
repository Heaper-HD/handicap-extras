package com.heaper.network;

import com.heaper.HandicapExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BipolarityPayload(int combat, int diet) implements CustomPacketPayload {
    public static final Type<BipolarityPayload> TYPE = new Type<>(HandicapExtras.id("bipolarity"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BipolarityPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BipolarityPayload::combat,
            ByteBufCodecs.VAR_INT, BipolarityPayload::diet,
            BipolarityPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
