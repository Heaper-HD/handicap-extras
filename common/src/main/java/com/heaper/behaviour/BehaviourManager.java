package com.heaper.behaviour;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicaps;
import com.heaper.combo.Combo;
import com.heaper.combo.ComboAnnouncer;
import com.heaper.combo.ExtraCombos;
import com.heaper.platform.ExtraEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public class BehaviourManager {
    private static LifecycleTracker<UUID, ServerBehaviour> TRACKER = new LifecycleTracker<>();
    private static final Map<UUID, Set<String>> ANNOUNCED = new HashMap<>();
    private static int ticks = 0;

    private BehaviourManager() {}

    public static void register() {
        ExtraEvents.SERVER_TICK.register(server -> {
            ComboAnnouncer.tick(server);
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
            ANNOUNCED.remove(id);
            ComboAnnouncer.clear();
            for (ServerBehaviour b : ExtraHandicaps.all()) {
                b.forget(id);
            }
            for (ServerBehaviour b : ExtraCombos.all()) {
                b.forget(id);
            }
        });

        ExtraEvents.PLAYER_RESPAWN.register(((_, newPlayer, _) ->
                TRACKER.forget(newPlayer.getUUID())));

        ExtraEvents.SERVER_STOPPED.register(server -> {
            TRACKER.clear();
            ANNOUNCED.clear();
            ticks = 0;
        });
    }

    static Set<ServerBehaviour> activeFor(Set<Handicap> owned) {
        ExtraCombos.Match match = ExtraCombos.match(owned);
        Set<ServerBehaviour> active = new LinkedHashSet<>();
        for (Handicap d : owned) {
            ExtraHandicap h = ExtraHandicaps.get(d);
            if (h != null && !match.suppressed().contains(d)) {
                active.add(h);
            }
        }
        active.addAll(match.combos());
        return active;
    }

    public static Set<ServerBehaviour> activeNow(ServerPlayer p) {
        HandicapState state = HandicapManager.state();
        return state == null ? Set.of() : activeFor(state.get(p.getUUID()));
    }

    private static void tickPlayer(ServerPlayer p, HandicapState state) {
        Set<ServerBehaviour> active = activeFor(state.get(p.getUUID()));
        boolean firstTick = !ANNOUNCED.containsKey(p.getUUID());
        Set<String> announced = ANNOUNCED.computeIfAbsent(p.getUUID(), k -> new HashSet<>());
        TRACKER.update(p.getUUID(), active,
                b -> {
                    b.onGive(p);
                    if (b instanceof Combo c && announced.add(c.id()) && !firstTick) {
                        ComboAnnouncer.queue(p, c);
                    }
                },
                b -> {
                    b.onRemove(p);
                    if (b instanceof Combo c) {
                        announced.remove(c.id());
                    }
                });
        for (ServerBehaviour b : active) {
            b.onTick(p);
        }
    }

    public static void onConsume(ServerPlayer p, ItemStack item) {
        for (ServerBehaviour b : activeNow(p)) {
            b.onConsume(p, item);
        }
    }

    public static void onPickup(ServerPlayer p, ItemEntity item) {
        for (ServerBehaviour b : activeNow(p)) {
            b.onPickup(p, item);
        }
    }

    public static void onEffectAdded(ServerPlayer p, MobEffectInstance effect) {
        for (ServerBehaviour b : activeNow(p)) {
            b.onEffectAdded(p, effect);
        }
    }
}
