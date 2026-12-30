package com.heaper.combo;

import com.handicap.Handicap;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

public abstract class Combo {
    private final String id;
    private final String firstId;
    private final String secondId;
    private Handicap first;
    private Handicap second;

    protected Combo(String id, String firstId, String secondId) {
        this.id = id;
        this.firstId = firstId;
        this.secondId = secondId;
    }

    public final String id() {
        return id;
    }

    final boolean matches(Set<Handicap> handicaps) {
        if (first == null) {
            first = Handicap.byId(firstId);
            second = Handicap.byId(secondId);
            if (first == null || second == null) {
                throw new IllegalStateException("Combo " + id + " uses an unknown handicap: " + firstId + " / " + secondId);
            }
        }
        return handicaps.contains(first) && handicaps.contains(second);
    }

    public void registerEvents() {}
    public void onStart(ServerPlayer p) {}
    public void onTick(ServerPlayer p) {}
    public void onStop(ServerPlayer p) {}

    protected  final boolean active(ServerPlayer p) {
        return ComboManager.isActive(p, id);
    }
}
