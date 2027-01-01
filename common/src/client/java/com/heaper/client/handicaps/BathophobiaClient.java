package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.client.effects.DeepVignette;
import com.heaper.handicaps.Bathophobia;
import net.minecraft.client.Minecraft;

public class BathophobiaClient extends ConditionRampHandicap {
    public BathophobiaClient() {
        super(ExtraHandicapTypes.BATHOPHOBIA, 0.01f, 0.03f, 1f,
                CameraShake.CHANNEL.bind(0.5f), DeepVignette.CHANNEL.bind(0.7f));
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return Bathophobia.depth(mc.player) > 0f;
    }

    @Override
    protected float target(Minecraft mc) {
        return Bathophobia.depth(mc.player);
    }
}
