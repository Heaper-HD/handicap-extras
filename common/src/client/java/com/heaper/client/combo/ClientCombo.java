package com.heaper.client.combo;

import com.heaper.client.ClientBehaviour;
import com.heaper.combo.ComboRegistry;

public class ClientCombo extends ClientBehaviour {
    protected ClientCombo(String id) {
        super(id);
        if (ComboRegistry.get(id) == null) {
            throw new IllegalStateException("No combo with id '" + id + "' in ComboRegistry");
        }
    }
}
