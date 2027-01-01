package com.heaper.handicaps.base;

import com.handicap.Handicap;
import com.heaper.handicap.ExtraHandicap;
import com.heaper.data.ExtraData;
import com.heaper.platform.ExtraEvents;
import com.heaper.handicap.HandicapCheck;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class Metabolism extends ExtraHandicap {
    private static final AttributeModifier.Operation OP = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
    private static final int SECONDS_TO_MAX = 3600;
    private static final float STEP = 0.05f;
    private static final List<Metabolism> ALL = new ArrayList<>();

    private final float exhaustionScale;
    private final double scale, speed, damage;
    private final String halfway, full;

    protected Metabolism(Handicap handicap, float exhaustionScale, double scale, double speed, double damage,
                         String halfway, String full) {

        super(handicap);
        this.exhaustionScale = exhaustionScale;
        this.scale = scale;
        this.speed = speed;
        this.damage = damage;
        this.halfway = halfway;
        this.full = full;
        ALL.add(this);
    }

    public static float exhaustionScale(Player p) {
        float s = 1f;
        for (Metabolism m : ALL) {
            if (HandicapCheck.has(p, m.handicap())) {
                s *= m.exhaustionScale;
            }
        }
        return s;
    }

    @Override
    public void onTick(ServerPlayer p) {
        ExtraData data = ExtraData.get(p.level().getServer());
        float before = data.drift(id(), p.getUUID());
        float d = Math.min(1f, before + 1f / SECONDS_TO_MAX);
        if (d != before) {
            data.setDrift(id(), p.getUUID(), d);
        }
        if (before <= 0.5f && d >= 0.5f) {
            overlay(p, halfway);
        } else if (before < 1f && d >= 1f) {
            overlay(p, full);
        }
        apply(p, (float) Math.floor(d / STEP) * STEP);
    }

    private void apply(ServerPlayer p, float q) {
        boolean on = q > 0f;
        setModifier(p, Attributes.SCALE, "scale", scale * q, OP, on);
        setModifier(p, Attributes.MOVEMENT_SPEED, "speed", speed * q, OP, on);
        setModifier(p, Attributes.ATTACK_DAMAGE, "damage", damage * q, OP, on);
    }

    @Override
    public void onRemove(ServerPlayer p) {
        apply(p, 0f);
        ExtraData.get(p.level().getServer()).clearDrift(id(), p.getUUID());
    }

    @Override
    public void registerEvents() {
        ExtraEvents.PLAYER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive) {
                ExtraData.get(newPlayer.level().getServer()).clearDrift(id(), newPlayer.getUUID());
            }
        });
    }
}
