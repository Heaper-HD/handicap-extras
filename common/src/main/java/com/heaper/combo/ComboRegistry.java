package com.heaper.combo;

public final class ComboRegistry {
    private static boolean initialized;

    private ComboRegistry() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;


    }
}
