package com.heaper.handicap;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.behaviour.ServerBehaviour;
import com.heaper.combo.ExtraCombos;
import net.minecraft.server.level.ServerPlayer;

public abstract class ExtraHandicap extends ServerBehaviour {
    private final Handicap handicap;

    protected ExtraHandicap(Handicap handicap) {
        super(handicap.id);
        this.handicap = handicap;
    }

    public final Handicap handicap() {
        return handicap;
    }

    @Override
    protected String modifierPrefix() {
        return id();
    }

    @Override
    protected boolean has(ServerPlayer p) {
        HandicapState state = HandicapManager.state();
        if (state == null || !state.has(p.getUUID(), handicap)) {
            return false;
        }
        return !ExtraCombos.isSuppressed(state.get(p.getUUID()), handicap);
    }
}
