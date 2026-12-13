package com.heaper.network;

import com.handicap.Handicap;

public class ExtraMask {
    public static final int BASE = 128;
    public static final int LIMIT = 192;

    private static volatile long mask = 0L;
    private static volatile long disabled = 0L;

    private ExtraMask() {}

    public static long pack(Iterable<Handicap> handicaps) {
        long m = 0L;
        for (Handicap d : handicaps) {
            int i = d.ordinal() - BASE;
            if (i >= 0 && i < 64) {
                m |= 1L << i;
            }
        }
        return m;
    }

    private static boolean test(Handicap d, long m) {
        int i = d.ordinal() - BASE;
        return i >= 0 && i < 64 && (m & (1L << i)) != 0;
    }

    public static boolean has(Handicap d) { return test(d, mask); }
    public static boolean disabled(Handicap d) { return test(d, disabled); }

    public static void apply(ExtraMaskPayload p) {
        mask = p.mask();
        disabled = p.disabled();
    }

    public static void reset() {
        mask = 0L;
        disabled = 0L;
    }
}
