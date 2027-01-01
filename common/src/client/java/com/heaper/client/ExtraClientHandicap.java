package com.heaper.client;

import com.handicap.Handicap;
import com.handicap.client.ClientState;
import com.heaper.Handicaps;

public abstract class ExtraClientHandicap extends ClientBehaviour {
    private final Handicap handicap;

    protected ExtraClientHandicap(String id) {
        super(id);
        this.handicap = Handicaps.require(id);
    }

    public final Handicap handicap() {
        return handicap;
    }

    protected boolean has() {
        return ClientState.has(handicap) && !ExtraClientHandicapManager.isSuppressed(handicap);
    }
}
