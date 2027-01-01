package com.heaper.client.handicap;

import com.handicap.Handicap;
import com.handicap.client.ClientState;import com.heaper.client.behaviour.ClientBehaviour;import com.heaper.client.behaviour.ClientBehaviourManager;

public abstract class ExtraClientHandicap extends ClientBehaviour {
    private final Handicap handicap;

    protected ExtraClientHandicap(Handicap handicap) {
        super(handicap.id);
        this.handicap = handicap;
    }

    public final Handicap handicap() {
        return handicap;
    }

    protected boolean has() {
        return ClientState.has(handicap) && !ClientBehaviourManager.isSuppressed(handicap);
    }
}
