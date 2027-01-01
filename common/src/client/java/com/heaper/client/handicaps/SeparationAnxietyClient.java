package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.SeparationAnxiety;
import net.minecraft.client.Minecraft;

public class SeparationAnxietyClient extends ConditionRampHandicap {
    public SeparationAnxietyClient() {
        super(ExtraHandicapTypes.SEPARATION_ANXIETY, 0.015f, 0.05f, 1f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return SeparationAnxiety.alone(mc.player);
    }
}
