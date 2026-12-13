package com.heaper.client.platform;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public interface ClientPlatform {
    <T extends CustomPacketPayload> void registerReceiver(CustomPacketPayload.Type<T> type, Consumer<T> handler);

    void sendToServer(CustomPacketPayload payload);

    void registerHud(Identifier id, Consumer<GuiGraphicsExtractor> render);
}
