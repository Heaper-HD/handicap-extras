package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.Acrophobia;
import net.minecraft.client.Minecraft;

public class AcrophobiaClient extends ConditionRampHandicap {
    public AcrophobiaClient() {
        super(ExtraHandicapTypes.ACROPHOBIA, 0.04f, 0.06f, 0.8f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Acrophobia.nearDrop(mc.player);
    }
}
