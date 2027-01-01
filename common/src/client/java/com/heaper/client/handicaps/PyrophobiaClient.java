package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.Pyrophobia;
import net.minecraft.client.Minecraft;

public class PyrophobiaClient extends ConditionRampHandicap {
    public PyrophobiaClient() {
        super(ExtraHandicapTypes.PYROPHOBIA, 0.05f, 0.04f, 1f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Pyrophobia.nearFire(mc.player);
    }
}
