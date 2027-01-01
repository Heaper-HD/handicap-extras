package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.StageFright;
import net.minecraft.client.Minecraft;

public class StageFrightClient extends ConditionRampHandicap {
    public StageFrightClient() {
        super(ExtraHandicapTypes.STAGE_FRIGHT, 0.03f, 0.05f, 0.4f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return StageFright.watched(mc.player);
    }
}
