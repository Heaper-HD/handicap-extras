package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.platform.ExtraEvents;
import net.minecraft.server.level.ServerPlayer;

public class Amnesia extends ExtraHandicap {
    public Amnesia() {
        super(ExtraHandicapTypes.AMNESIA);
    }

    @Override
    public void registerEvents() {
        ExtraEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer p && has(p)) {
                p.setRespawnPosition(null, false);
            }
        });

        ExtraEvents.PLAYER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive && has(newPlayer)) {
                overlay(newPlayer, "Where... where do i live again?");
            }
        });
    }
}
