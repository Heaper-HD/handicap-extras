package com.heaper.client.platform;

import com.heaper.platform.Event;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;

public final class ExtraClientEvents {
    public static final Event<Consumer<Minecraft>> CLIENT_TICK = new Event<>();
    public static final Event<Consumer<Minecraft>> CLIENT_DISCONNECT = new Event<>();

    private ExtraClientEvents() {}

    public static void clientTick(Minecraft mc) {
        CLIENT_TICK.listeners().forEach(l -> l.accept(mc));
    }

    public static void clientDisconnect(Minecraft mc) {
        CLIENT_DISCONNECT.listeners().forEach(l -> l.accept(mc));
    }
}
