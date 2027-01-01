package com.heaper;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.combo.ComboRegistry;
import net.minecraft.server.level.ServerPlayer;

public abstract class ExtraHandicap extends ServerBehaviour {
    private final Handicap handicap;

    protected ExtraHandicap(String id) {
        super(id);
        this.handicap = Handicaps.require(id);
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
        return !ComboRegistry.isSuppressed(state.get(p.getUUID()), handicap);
    }
}
