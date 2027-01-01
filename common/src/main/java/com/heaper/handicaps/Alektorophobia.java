package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.handicaps.base.PanicPhobia;
import com.heaper.util.Nearby;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;

public class Alektorophobia extends PanicPhobia {
    public Alektorophobia() {
        super(ExtraHandicapTypes.ALEKTOROPHOBIA, -0.25, -0.2, 0, "A chicken! Stay calm...");
    }

    public static boolean nearChicken(Player p) {
        return Nearby.any(p, 6, Chicken.class, c -> true);
    }

    @Override
    protected boolean triggered(ServerPlayer p) {
        return nearChicken(p);
    }
}
