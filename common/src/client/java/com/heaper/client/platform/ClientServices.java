package com.heaper.client.platform;

public final class ClientServices {
    private static ClientPlatform platform;

    private ClientServices() {}

    public static void set(ClientPlatform p) {
        platform = p;
    }

    public static ClientPlatform platform() {
        if (platform == null) {
            throw new IllegalStateException("ClientPlatform used before the loader set it");
        }
        return platform;
    }
}
