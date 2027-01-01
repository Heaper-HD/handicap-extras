package com.heaper.client.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.EchoInput;
import com.heaper.client.handicap.ExtraClientHandicap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class EchopraxiaClient extends ExtraClientHandicap {
    private static final double RANGE = 8.0;

    private int targetId = -1;
    private boolean targetWasOnGround = true;

    public EchopraxiaClient() {
        super(ExtraHandicapTypes.ECHOPRAXIA);
    }

    private static LivingEntity findTarget(Minecraft mc) {
        LocalPlayer self = mc.player;
        LivingEntity best = null;
        double bestDist = RANGE * RANGE;

        for (Player other : mc.level.players()) {
            if (other == self || other.isSpectator()) {
                continue;
            }
            double d = other.distanceToSqr(self);
            if (d < bestDist) {
                bestDist = d;
                best = other;
            }
        }
        if (best != null) {
            return best;
        }

        for (Mob mob : mc.level.getEntitiesOfClass(Mob.class, self.getBoundingBox().inflate(RANGE), Entity::isAlive)) {
            double d = mob.distanceToSqr(self);
            if (d < bestDist) {
                bestDist = d;
                best = mob;
            }
        }
        return best;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            return;
        }
        LivingEntity target = findTarget(mc);
        if (target == null) {
            targetId = -1;
            EchoInput.reset();
            return;
        }

        if (target.getId() != targetId) {
            targetId = target.getId();
            targetWasOnGround = target.onGround();
        }

        boolean onGround = target.onGround();
        if (targetWasOnGround && !onGround && target.getDeltaMovement().y > 0) {
            EchoInput.jump = true;
        }
        targetWasOnGround = onGround;

        EchoInput.shift = target.isCrouching();
    }

    @Override
    public void onRemove(Minecraft mc) {
        targetId = -1;
        EchoInput.reset();
    }
}
