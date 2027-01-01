package com.heaper.handicaps.base;

import com.handicap.Handicap;
import com.heaper.handicap.ExtraHandicap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public abstract class PanicPhobia extends ExtraHandicap {
    private static final AttributeModifier.Operation OP = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;

    private final double slow, weak, mining;
    private final String message;
    private final Set<UUID> panicking = new HashSet<>();

    protected PanicPhobia(Handicap handicap, double slow, double weak, double mining, String message) {
        super(handicap);
        this.slow = slow;
        this.weak = weak;
        this.mining = mining;
        this.message = message;
    }

    protected abstract boolean triggered(ServerPlayer p);

    @Override
    public void onTick(ServerPlayer p) {
        apply(p, triggered(p));
    }

    private void apply(ServerPlayer p, boolean afraid) {
        setModifier(p, Attributes.MOVEMENT_SPEED, "slow", slow, OP, afraid && slow != 0);
        setModifier(p, Attributes.MOVEMENT_SPEED, "weak", weak, OP, afraid && weak != 0);
        setModifier(p, Attributes.MOVEMENT_SPEED, "mining", mining, OP, afraid && mining != 0);

        if (afraid && panicking.add(p.getUUID())) {
            overlay(p, message);
        } else if (!afraid) {
            panicking.remove(p.getUUID());
        }
    }

    @Override
    public void onRemove(ServerPlayer p) {
        apply(p, false);
    }

    @Override
    public void forget(UUID player) {
        panicking.remove(player);
    }
}
