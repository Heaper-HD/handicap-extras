package com.heaper.client;

public final class EchoInput {
    public static boolean jump = false;
    public static boolean shift = false;

    private EchoInput() {}

    public static void reset() {
        jump = false;
        shift = false;
    }
}
