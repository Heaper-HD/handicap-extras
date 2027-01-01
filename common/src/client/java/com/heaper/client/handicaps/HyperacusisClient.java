package com.heaper.client.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.client.handicap.ExtraClientHandicap;
import com.heaper.client.effects.CameraShake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.WeighedSoundEvents;

public class HyperacusisClient extends ExtraClientHandicap implements SoundEventListener {
    private static final String[] LOUD = {
            "explode", "anvil.land", "bell", "ghast.shoot", "ghast.warn", "ghast.scream",
            "thunder", "roar", "sonic_boom", "horn", "firework_rocket.blast", "growl"
    };
    private static final float TRIGGER = 0.25f;
    private static final float DECAY = 0.035f;
    private static final double MAX_DRAG = 0.5;

    private boolean listening = false;
    private boolean active = false;
    private float stun = 0f;

    public HyperacusisClient() {
        super(ExtraHandicapTypes.HYPERACUSIS);
    }

    @Override
    public void onGive(Minecraft mc) {
        if (!listening) {
            mc.getSoundManager().addListener(this);
            listening = true;
        }
        active = true;
    }

    @Override
    public void onTick(Minecraft mc) {
        active = true;
        LocalPlayer p = mc.player;
        if (p == null || stun <= 0f) {
            CameraShake.CHANNEL.clear(id());
            return;
        }
        stun = Math.max(0f, stun - DECAY);
        CameraShake.CHANNEL.set(id(), stun);
        double drag = 1.0 - MAX_DRAG * stun;
        p.setDeltaMovement(p.getDeltaMovement().multiply(drag, 1.0, drag));
    }

    @Override
    public void onRemove(Minecraft mc) {
        active = false;
        stun = 0f;
        CameraShake.CHANNEL.clear(id());
    }

    private static boolean isLoud(String path) {
        for (String key : LOUD) {
            if (path.contains(key)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onPlaySound(SoundInstance sound, WeighedSoundEvents soundEvent, float range, boolean soundEngineLoaded) {
        if (!soundEngineLoaded) {
            return;
        }

        LocalPlayer p = Minecraft.getInstance().player;
        if (!active || p == null || !isLoud(sound.getIdentifier().getPath())) {
            return;
        }

        double dist = 0;
        if (!sound.isRelative()) {
            double dx = sound.getX() - p.getX();
            double dy = sound.getY() - p.getEyeY();
            double dz = sound.getZ() - p.getZ();
            dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        float loudness = Math.clamp(sound.getVolume() * (1f - (float) dist / Math.max(range, 1f)), 0f, 1f);
        if (loudness < TRIGGER) {
            return;
        }

        stun = Math.max(stun, loudness);
        p.setXRot(Math.clamp(p.getXRot() + (p.getRandom().nextFloat() - 0.5f) * 14f * loudness, -90f, 90f));
        p.setYRot(p.getYRot() + (p.getRandom().nextFloat() - 0.5f) * 18f * loudness);

    }
}
