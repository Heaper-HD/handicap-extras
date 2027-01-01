package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.Alektorophobia;
import net.minecraft.client.Minecraft;

public class AlektorophobiaClient extends ConditionRampHandicap {
    public AlektorophobiaClient() {
        super(ExtraHandicapTypes.ALEKTOROPHOBIA, 0.05f, 0.04f, 0.8f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Alektorophobia.nearChicken(mc.player);
    }
}
