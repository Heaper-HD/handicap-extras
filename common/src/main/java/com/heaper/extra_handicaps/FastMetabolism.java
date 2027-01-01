package com.heaper.extra_handicaps;

import com.heaper.ExtraHandicapTypes;

public class FastMetabolism extends Metabolism {
    public FastMetabolism() {
        super(ExtraHandicapTypes.FAST_METABOLISM, 1.75f, -0.15, 0.15, -0.25,
                "You feel lighter...", "You're skin and bones, but quick on your feet");
    }
}
