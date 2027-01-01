package com.heaper.client.handicaps.base;

import com.handicap.Handicap;
import com.heaper.client.handicap.ExtraClientHandicap;
import com.heaper.client.effects.EffectChannel;
import net.minecraft.client.Minecraft;

import java.util.List;

public abstract class ConditionRampHandicap extends ExtraClientHandicap {
    private final float rampUp;
    private final float rampDown;
    private final float maxIntensity;
    private final List<EffectChannel.Binding> effects;
    private float intensity = 0f;

    protected ConditionRampHandicap(Handicap handicap, float rampUp, float rampDown, float maxIntensity, EffectChannel.Binding... effects) {
        super(handicap);
        this.rampUp = rampUp;
        this.rampDown = rampDown;
        this.maxIntensity = maxIntensity;
        this.effects = List.of(effects);
    }

    protected float target(Minecraft mc) {
        return condition(mc) ? maxIntensity : 0f;
    }

    protected abstract boolean condition(Minecraft mc);

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        float target = target(mc);
        intensity = intensity < target
                ? Math.min(target, intensity + rampUp)
                : Math.max(target, intensity - rampDown);
        for (EffectChannel.Binding effect : effects) {
            effect.set(id(), intensity);
        }
    }

    @Override
    public void onRemove(Minecraft mc) {
        intensity = 0f;
        for (EffectChannel.Binding effect : effects) {
            effect.clear(id());
        }
    }

    protected float intensity() {
        return intensity;
    }
}
