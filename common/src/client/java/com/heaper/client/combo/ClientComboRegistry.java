package com.heaper.client.combo;

import java.util.HashMap;
import java.util.Map;

public final class ClientComboRegistry {
    private static final Map<String, ClientCombo> COMBOS = new HashMap<>();

    private ClientComboRegistry() {}

    public static void register(ClientCombo combo) {
        COMBOS.put(combo.id(), combo);
    }

    public static ClientCombo get(String id) {
        return COMBOS.get(id);
    }

    public static void init() {

    }
}
