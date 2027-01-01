package com.heaper.extra_handicaps;

import com.heaper.ExtraHandicapTypes;

public class SlowMetabolism extends Metabolism {
    public SlowMetabolism() {
        super(ExtraHandicapTypes.SLOW_METABOLISM, 0.5f, 0.2, -0.15, -0.25,
                "You feel heavier...", "You're slow, but hit like a truck");
    }
}
