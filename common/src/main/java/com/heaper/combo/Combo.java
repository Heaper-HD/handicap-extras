package com.heaper.combo;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.behaviour.ServerBehaviour;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Combo extends ServerBehaviour {
    private final Set<Handicap> requires;
    private final Set<Handicap> suppresses;

    public Combo(String id, Set<Handicap> requires, Set<Handicap> suppresses) {
        super(id);
        if (requires.size() < 2) {
            throw new IllegalArgumentException("Combo " + id + " needs at least tew handicaps");
        }
        if (!requires.containsAll(suppresses)) {
            throw new IllegalArgumentException("Combo " + id + " can only suppress handicaps it requires");
        }
        this.requires = Collections.unmodifiableSet(EnumSet.copyOf(requires));
        this.suppresses = suppresses.isEmpty()
                ? Set.of()
                : Collections.unmodifiableSet(EnumSet.copyOf(requires));
    }

    public Combo(String id, Set<Handicap> requires) {
        this(id, requires, Set.of());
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
}
