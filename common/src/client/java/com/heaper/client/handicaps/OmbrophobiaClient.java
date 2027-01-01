package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.Ombrophobia;
import net.minecraft.client.Minecraft;

public class OmbrophobiaClient extends ConditionRampHandicap {
    public OmbrophobiaClient() {
        super(ExtraHandicapTypes.OMBROPHOBIA, 0.05f, 0.04f, 0.6f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Ombrophobia.inRain(mc.player);
    }
}
