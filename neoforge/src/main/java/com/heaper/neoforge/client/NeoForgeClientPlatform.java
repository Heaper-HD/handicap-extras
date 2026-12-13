package com.heaper.neoforge.client;

import com.heaper.client.platform.ClientPlatform;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class NeoForgeClientPlatform implements ClientPlatform {
    private final List<Consumer<RegisterClientPayloadHandlersEvent>> receivers = new ArrayList<>();
    private final List<Consumer<RegisterGuiLayersEvent>> layers = new ArrayList<>();

    @Override
    public <T extends CustomPacketPayload> void registerReceiver(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
        receivers.add(e -> e.register(type, (payload, ctx) -> ctx.enqueueWork(() -> handler.accept(payload))));
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    @Override
    public void registerHud(Identifier id, Consumer<GuiGraphicsExtractor> render) {
        layers.add(e -> e.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, id, (g, delta) -> render.accept(g)));
    }

    void applyReceivers(RegisterClientPayloadHandlersEvent event) {
        receivers.forEach(r -> r.accept(event));
    }

    void applyLayers(RegisterGuiLayersEvent event) {
        layers.forEach(l -> l.accept(event));
    }
}
