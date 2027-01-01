package com.heaper.client.combo;

import com.heaper.client.behaviour.ClientBehaviour;
import com.heaper.combo.Combo;

public abstract class ClientCombo extends ClientBehaviour {
    private final Combo combo;

    protected ClientCombo(Combo combo) {
        super(combo.id());
        this.combo = combo;
    }

    public final Combo combo() {
        return combo;
    }
}
