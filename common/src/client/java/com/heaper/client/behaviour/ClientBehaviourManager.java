package com.heaper.client.behaviour;

import com.handicap.Handicap;
import com.handicap.client.ClientState;
import com.heaper.behaviour.LifecycleTracker;
import com.heaper.client.handicap.ExtraClientHandicap;
import com.heaper.client.handicap.ExtraClientHandicaps;
import com.heaper.client.combo.ClientCombo;
import com.heaper.client.combo.ExtraClientCombos;
import com.heaper.client.effects.EffectChannel;
import com.heaper.client.platform.ExtraClientEvents;
import com.heaper.combo.Combo;
import com.heaper.combo.ExtraCombos;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

public class ClientBehaviourManager {
    private static final Object LOCAL = new Object();
    private static final LifecycleTracker<Object, ClientBehaviour> TRACKER = new LifecycleTracker<>();
    private static Set<Handicap> suppressed = EnumSet.noneOf(Handicap.class);

    private ClientBehaviourManager() {}

    static Set<ClientBehaviour> activeNow() {
        Set<Handicap> owned = EnumSet.noneOf(Handicap.class);
        for (Handicap d : Handicap.values()) {
            if (ClientState.has(d)) {
                owned.add(d);
            }
        }
        ExtraCombos.Match match = ExtraCombos.match(owned);
        suppressed = match.suppressed();

        Set<ClientBehaviour> active = new LinkedHashSet<>();
        for (ExtraClientHandicap h : ExtraClientHandicaps.all()) {
            if (owned.contains(h.handicap()) && !suppressed.contains(h.handicap())) {
                active.add(h);
            }
        }
        for (Combo c : match.combos()) {
            ClientCombo cc = ExtraClientCombos.get(c);
            if (cc != null) {
                active.add(cc);
            }
        }
        return active;
    }

    public static void register() {
        ExtraClientEvents.CLIENT_TICK.register(mc -> {
            if (mc.player == null) {
                return;
            }

            Set<ClientBehaviour> active = activeNow();
            TRACKER.update(LOCAL, active,b -> b.onGive(mc),b -> b.onRemove(mc));
            for (ClientBehaviour b : active) {
                b.onTick(mc);
            }
        });

        ExtraClientEvents.CLIENT_DISCONNECT.register(mc -> mc.execute(() -> {
            for (ClientBehaviour b : TRACKER.forget(LOCAL)) {
                b.onRemove(mc);
            }
            suppressed = EnumSet.noneOf(Handicap.class);
            EffectChannel.resetAll();
        }));
    }

    public static boolean isSuppressed(Handicap d) {
        return suppressed.contains(d);
    }
}
