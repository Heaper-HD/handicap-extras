package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.platform.ExtraEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Haphephobia extends ExtraHandicap {
    private static final int COOLDOWN_TICKS = 40;
    private static final double RECOIL = 0.5;

    private final Map<UUID, Integer> cooldown = new HashMap<>();

    public Haphephobia() {
        super(ExtraHandicapTypes.HAPHEPHOBIA);
    }

    @Override
    public void registerEvents() {
        ExtraEvents.SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (!has(p)) {
                    continue;
                }
                cooldown.computeIfPresent(p.getUUID(), (id, t) -> t > 1 ? t - 1 : null);
                if (cooldown.containsKey(p.getUUID()) || p.isSpectator() || p.isSleeping()) {
                    continue;
                }
                Entity toucher = firstToucher(p);
                if (toucher != null) {
                    flinch(p, toucher);
                }
            }
        });
    }

    private static Entity firstToucher(ServerPlayer p) {
        for (Entity e : p.level().getEntities(p, p.getBoundingBox().inflate(0.05),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && !p.isPassengerOfSameVehicle(e))) {
            return e;
        }
        return null;
    }

    private void flinch(ServerPlayer p, Entity toucher) {
        Vec3 away = p.position().subtract(toucher.position()).multiply(1, 0, 1);
        if (away.lengthSqr() < 1.0E-4) {
            double a = p.getRandom().nextDouble() * Math.PI * 2;
            away = new Vec3(Math.cos(a), 0, Math.sin(a));
        }
        away = away.normalize().scale(RECOIL);

        impulse(p, away.x, 0.25, away.z);
        jolt(p, (p.getRandom().nextFloat() - 0.5f) * 20f, (p.getRandom().nextFloat() - 0.5f) * 30f);
        overlay(p, "Don't touch me!");
        cooldown.put(p.getUUID(), COOLDOWN_TICKS);
    }

    @Override
    public void onRemove(ServerPlayer p) {
        cooldown.remove(p.getUUID());
    }

    @Override
    public void forget(UUID player) {
        cooldown.remove(player);
    }
}
