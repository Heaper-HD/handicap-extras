package com.heaper.neoforge.client;

import com.heaper.client.platform.ClientPlatform;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class NeoForgeClientPlatform implements ClientPlatform {
    private final List<Consumer<RegisterClientPayloadHandlersEvent>> receivers = new ArrayList<>();
    private final List<Consumer<RegisterHudLayersEvent>> layers = new ArrayList<>();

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
        layers.add(e -> e.registerAbove(VanillaHudLayers.CAMERA_OVERLAYS, id, render::accept));
    }

    void applyReceivers(RegisterClientPayloadHandlersEvent event) {
        receivers.forEach(r -> r.accept(event));
    }

    void applyLayers(RegisterHudLayersEvent event) {
        layers.forEach(l -> l.accept(event));
    }
}
