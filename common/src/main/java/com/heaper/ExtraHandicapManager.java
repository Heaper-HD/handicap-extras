package com.heaper;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.combo.ComboManager;
import com.heaper.platform.ExtraEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public class ExtraHandicapManager {
    private static LifecycleTracker<UUID> TRACKER = new LifecycleTracker<>();
    private static int ticks = 0;

    private ExtraHandicapManager() {}

    public static void register() {
        ExtraEvents.SERVER_TICK.register(server -> {
            if (++ticks < 20) {
                return;
            }
            ticks = 0;

            HandicapState state = HandicapManager.state();
            if (state == null) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickPlayer(player, state);
            }
        });

        ExtraEvents.PLAYER_DISCONNECT.register((player, _) -> {
            UUID id = player.getUUID();
            TRACKER.forget(id);
            for (ExtraHandicap h : ExtraHandicapsRegistry.all()) {
                h.forget(id);
            }
            ComboManager.forget(id);
        });

        ExtraEvents.PLAYER_RESPAWN.register(((_, newPlayer, _) ->
                TRACKER.forget(newPlayer.getUUID())));

        ExtraEvents.SERVER_STOPPED.register(server -> {
            TRACKER.clear();
            ticks = 0;
            ComboManager.clear();
        });
    }

    private static void tickPlayer(ServerPlayer p, HandicapState state) {
        Set<Handicap> current = EnumSet.noneOf(Handicap.class);
        for (Handicap d : state.get(p.getUUID())) {
            if (ExtraHandicapsRegistry.get(d) != null) {
                current.add(d);
            }
        }

        TRACKER.update(p.getUUID(), current,
                d -> ExtraHandicapsRegistry.get(d).onGive(p),
                d -> ExtraHandicapsRegistry.get(d).onRemove(p));

        for (Handicap d : current) {
            ExtraHandicapsRegistry.get(d).onTick(p);
        }

        ComboManager.tick(p, state.get(p.getUUID()));
    }

    public static void onConsume(ServerPlayer p, ItemStack item) {
        HandicapState state = HandicapManager.state();
        if (state == null) {
            return;
        }
        for (Handicap d : state.get(p.getUUID())) {
            ExtraHandicap h = ExtraHandicapsRegistry.get(d);
            if (h != null) {
                h.onConsume(p, item);
            }
        }
    }

    public static void onPickup(ServerPlayer p, ItemEntity item) {
        HandicapState state = HandicapManager.state();
        if (state == null) {
            return;
        }
        for (Handicap d : state.get(p.getUUID())) {
            ExtraHandicap h = ExtraHandicapsRegistry.get(d);
            if (h != null) {
                h.onPickup(p, item);
            }
        }
    }

    public static void onEffectAdded(ServerPlayer p, MobEffectInstance effect) {
        HandicapState state = HandicapManager.state();
        if (state == null) {
            return;
        }
        for (Handicap d : state.get(p.getUUID())) {
            ExtraHandicap h = ExtraHandicapsRegistry.get(d);
            if (h != null) {
                h.onEffectAdded(p, effect);
            }
        }
    }
}
