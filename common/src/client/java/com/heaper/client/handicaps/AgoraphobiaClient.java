package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.Agoraphobia;
import net.minecraft.client.Minecraft;

public class AgoraphobiaClient extends ConditionRampHandicap {
    public AgoraphobiaClient() {
        super(ExtraHandicapTypes.AGORAPHOBIA, 0.01f, 0.04f, 0.7f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Agoraphobia.exposed(mc.player);
    }
}
