package com.heaper.handicaps;

import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import net.minecraft.world.entity.player.Player;

public class Anemia extends ExtraHandicap {
    private static final float REGEN_FACTOR = 0.25f;

    public Anemia() {
        super(ExtraHandicapTypes.ANEMIA);
    }

    public static float scale(Player p, float amount) {
        HandicapState state = HandicapManager.state();
        if ( state != null && state.has(p.getUUID(), ExtraHandicapTypes.ANEMIA)) {
            return amount * REGEN_FACTOR;
        }
        return amount;
    }
}
