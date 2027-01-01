package com.heaper.client.behaviour;

import net.minecraft.client.Minecraft;

public abstract class ClientBehaviour {
    private final String id;

    protected ClientBehaviour(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public void onGive(Minecraft mc) {}
    public void onRemove(Minecraft mc) {}
    public void onTick(Minecraft mc) {}
}
