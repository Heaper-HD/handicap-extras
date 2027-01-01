package com.heaper.extra_handicaps;

import com.heaper.ExtraHandicapTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class Ombrophobia extends PanicPhobia {
    public Ombrophobia() {
        super(ExtraHandicapTypes.OMBROPHOBIA, -0.2, 0, -0.2, "The rain! Find cover!");
    }

    public static boolean inRain(Player p) {
       return p.level().isRainingAt(p.blockPosition().above());
    }

    @Override
    protected boolean triggered(ServerPlayer p) {
        return inRain(p);
    }
}
