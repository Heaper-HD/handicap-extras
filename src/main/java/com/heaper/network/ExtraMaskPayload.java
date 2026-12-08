package com.heaper.network;

import com.heaper.HandicapExtras;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ExtraMaskPayload(long mask, long disabled) implements CustomPacketPayload {
    public static final Type<ExtraMaskPayload> TYPE = new Type<>(HandicapExtras.id("extra_mask"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExtraMaskPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, ExtraMaskPayload::mask,
            ByteBufCodecs.VAR_LONG, ExtraMaskPayload::disabled,
            ExtraMaskPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
