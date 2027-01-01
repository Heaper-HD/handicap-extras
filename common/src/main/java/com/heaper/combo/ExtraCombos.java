package com.heaper.combo;

import com.handicap.Handicap;
import com.heaper.combo.combos.Firestarter;
import com.heaper.handicap.ExtraHandicapTypes;

import java.util.*;

public final class ExtraCombos {
    private static final Map<String, Combo> BY_ID = new LinkedHashMap<>();

    public static final Combo ZERO_SUM = register(new Combo("zero_sum",
            Set.of(ExtraHandicapTypes.FEATHERWEIGHT, ExtraHandicapTypes.HEAVYWEIGHT),
            Set.of(ExtraHandicapTypes.FEATHERWEIGHT, ExtraHandicapTypes.HEAVYWEIGHT)));
    public static final Combo SILENCE = register(new Combo("silence",
            Set.of(Handicap.DEAF, ExtraHandicapTypes.HYPERACUSIS),
            Set.of(ExtraHandicapTypes.HYPERACUSIS)));
    public static final Firestarter FIRESTARTER = register(new Firestarter());

    private static boolean frozen = false;

    public record Match(List<Combo> combos, Set<Handicap> suppressed) {}

    private ExtraCombos() {}

    private static <T extends Combo> T register(T combo) {
        if (frozen) {
            throw new IllegalStateException("Combo registry is frozen");
        }
        if (BY_ID.putIfAbsent(combo.id(), combo) != null) {
            throw new IllegalStateException("Combo '" + combo.id() + "' was already registered");
        }
        combo.registerEvents();
        return combo;
    }

    public static Combo get(String id) {
        return BY_ID.get(id);
    }

    public static Collection<Combo> all() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static Match match(Set<Handicap> owned) {
        List<Combo> combos = new ArrayList<>();
        Set<Handicap> suppressed = EnumSet.noneOf(Handicap.class);
        for (Combo c : BY_ID.values()) {
            if (c.matches(owned)) {
                combos.add(c);
                suppressed.addAll(c.suppresses());
            }
        }
        return new Match(combos, suppressed);
    }

    public static boolean isSuppressed(Set<Handicap> owned, Handicap d) {
        for (Combo c : BY_ID.values()) {
            if (c.suppresses().contains(d) && c.matches(owned)) {
                return true;
            }
        }
        return false;
    }

    public static void init() {
        frozen = true;
    }
}
