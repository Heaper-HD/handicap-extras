package com.heaper.client.extra_handicaps;

import com.heaper.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.extra_handicaps.Ombrophobia;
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
