package com.heaper.client.handicaps;

import com.heaper.client.handicaps.base.ConditionRampHandicap;import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.effects.CameraShake;
import com.heaper.handicaps.SocialAnxiety;
import net.minecraft.client.Minecraft;

public class SocialAnxietyClient extends ConditionRampHandicap {
    public SocialAnxietyClient() {
        super(ExtraHandicapTypes.SOCIAL_ANXIETY, 0.02f, 0.05f, 0.9f, CameraShake.CHANNEL.bind());
    }

    @Override
    protected boolean condition(Minecraft mc) {
        return SocialAnxiety.crowded(mc.player);
    }
}
