package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.handicaps.base.Metabolism;

public class SlowMetabolism extends Metabolism {
    public SlowMetabolism() {
        super(ExtraHandicapTypes.SLOW_METABOLISM, 0.5f, 0.2, -0.15, -0.25,
                "You feel heavier...", "You're slow, but hit like a truck");
    }
}
