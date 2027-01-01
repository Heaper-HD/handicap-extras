package com.heaper.client.extra_handicaps;

import com.heaper.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.extra_handicaps.Arachnophobia;
import net.minecraft.client.Minecraft;

public class ArachnophobiaClient extends ConditionRampHandicap {
    public ArachnophobiaClient() {
        super(ExtraHandicapTypes.ARACHNOPHOBIA, 0.05f, 0.04f, 1f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Arachnophobia.nearSpiders(mc.player);
    }
}
