package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.handicaps.base.PanicPhobia;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Bathophobia extends PanicPhobia {
    public Bathophobia() {
        super(ExtraHandicapTypes.BATHOPHOBIA, -0.2, 0, -0.2, "You're so deep. the walls feel heavy.");
    }

    public static float depth(Player p) {
        if (p.level().dimension() != Level.OVERWORLD || p.getY() >= 0) {
            return 0f;
        }
        return Math.clamp((float) -p.getY() / 64f, 0f, 1f);
    }

    @Override
    protected boolean triggered(ServerPlayer p) {
        return depth(p) > 0f;
    }
}
