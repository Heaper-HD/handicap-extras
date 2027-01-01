package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.SquintOverlay;
import com.heaper.handicaps.Photophobia;
import net.minecraft.client.Minecraft;

public class PhotophobiaClient extends ConditionRampHandicap {
    public PhotophobiaClient() {
        super(ExtraHandicapTypes.PHOTOPHOBIA, 0.04f, 0.05f, 1f, SquintOverlay.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Photophobia.dazzled(mc.player);
    }
}
