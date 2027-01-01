package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.handicaps.base.Metabolism;

public class FastMetabolism extends Metabolism {
    public FastMetabolism() {
        super(ExtraHandicapTypes.FAST_METABOLISM, 1.75f, -0.15, 0.15, -0.25,
                "You feel lighter...", "You're skin and bones, but quick on your feet");
    }
}
