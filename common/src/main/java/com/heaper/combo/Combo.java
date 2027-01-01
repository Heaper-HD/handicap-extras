package com.heaper.combo;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.Handicaps;
import com.heaper.ServerBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Combo extends ServerBehaviour {
    private final Set<Handicap> requires;
    private final Set<Handicap> suppresses;

    public Combo(String id, Set<String> requires, Set<String> suppresses) {
        super(id);
        if (requires.size() < 2) {
            throw new IllegalArgumentException("Combo " + id + " needs at least tew handicaps");
        }
        this.requires = resolve(requires);
        this.suppresses = resolve(suppresses);
        if (!this.requires.containsAll(this.suppresses)) {
            throw new IllegalArgumentException("Combo " + id + " can only suppress handicaps it requires");
        }
    }

    public Combo(String id, Set<String> requires) {
        this(id, requires, Set.of());
    }

    private static Set<Handicap> resolve(Set<String> ids) {
        Set<Handicap> set = EnumSet.noneOf(Handicap.class);
        for (String hid : ids) {
            set.add(Handicaps.require(hid));
        }
        return Collections.unmodifiableSet(set);
    }

    public final Set<Handicap> requires() {
        return requires;
    }

    public final Set<Handicap> suppresses() {
        return suppresses;
    }

    public final boolean matches(Set<Handicap> owned) {
        return owned.containsAll(requires);
    }

    @Override
    protected String modifierPrefix() {
        return "combo_" + id();
    }

    @Override
    protected boolean has(ServerPlayer p) {
        HandicapState state = HandicapManager.state();
        return state != null && matches(state.get(p.getUUID()));
    }

    public void announce(ServerPlayer p) {
        p.sendOverlayMessage(Component.translatable("handicap_extras.combo." + id()));
    }
}
