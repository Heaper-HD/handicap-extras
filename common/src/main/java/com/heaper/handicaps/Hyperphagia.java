package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import net.minecraft.server.level.ServerPlayer;

public class Hyperphagia extends ExtraHandicap {
    private static final float EXHAUSTION_PER_SECOND = 0.25f;

    public Hyperphagia() {
        super(ExtraHandicapTypes.HYPERPHAGIA);
    }

    @Override
    public void onTick(ServerPlayer p) {
        p.causeFoodExhaustion(EXHAUSTION_PER_SECOND);
    }
}
