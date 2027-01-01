package com.heaper.combo.combos;

import com.heaper.combo.Combo;
import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.handicaps.Pyromania;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class Firestarter extends Combo {
    public Firestarter() {
        super("firestarter", Set.of(ExtraHandicapTypes.PYROMANIA, ExtraHandicapTypes.PYROPHOBIA));
    }

    @Override
    public void registerEvents() {
        Pyromania.FIRE_STARTED.register((p, pos) -> {
            if (has(p)) {
                react(p, pos);
            }
        });
    }

    private void react(ServerPlayer p, BlockPos fire) {
        Vec3 away = p.position().subtract(Vec3.atCenterOf(fire)).multiply(1, 0, 1);
        if (away.lengthSqr() < 1.0E-4) {
            away = p.getLookAngle().reverse().multiply(1, 0, 1);
        }
        away = away.normalize().scale(0.8);
        impulse(p, away.x, 0.35, away.z);
        p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0));
        overlay(p, "You lit it... and now you can't stand it!");
    }
}
