package com.heaper.client.combo;

import com.heaper.combo.Combo;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ExtraClientCombos {
    private static final Map<Combo, ClientCombo> BY_COMBO = new HashMap<>();

    private static boolean frozen = false;

    private ExtraClientCombos() {}

    private static <T extends ClientCombo> T register(T c) {
        if (frozen) {
            throw new IllegalStateException("Client combo registry is frozen");
        }
        if (BY_COMBO.putIfAbsent(c.combo(), c) != null) {
            throw new IllegalStateException("Client combo '" + c.id() + "' was already registered.");
        }
        return c;
    }

    public static ClientCombo get(Combo c) {
        return BY_COMBO.get(c);
    }

    public static Collection<ClientCombo> all() {
        return Collections.unmodifiableCollection(BY_COMBO.values());
    }

    public static void init() {
        frozen = true;
    }
}
