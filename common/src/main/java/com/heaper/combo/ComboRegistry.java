package com.heaper.combo;

import com.handicap.Handicap;
import com.heaper.extra_handicaps.Featherweight;

import java.util.*;

public class ComboRegistry {
    private static final Map<String, Combo> COMBOS = new LinkedHashMap<>();
    private static boolean frozen = false;

    public record Match(List<Combo> combos, Set<Handicap> suppressed) {}

    private ComboRegistry() {}

    public static void register(Combo combo) {
        if (frozen) {
            throw new IllegalStateException("Combo registry is frozen");
        }
        if (COMBOS.containsKey(combo.id())) {
            throw new IllegalStateException("Combo '" + combo.id() + "' was already registered.");
        }
        COMBOS.put(combo.id(), combo);
        combo.registerEvents();
    }

    public static Combo get(String id) {
        return COMBOS.get(id);
    }

    public static Collection<Combo> all() {
        return Collections.unmodifiableCollection(COMBOS.values());
    }

    public static Match match(Set<Handicap> owned) {
        List<Combo> combos = new ArrayList<>();
        Set<Handicap> suppressed = EnumSet.noneOf(Handicap.class);
        for (Combo c : COMBOS.values()) {
            if (c.matches(owned)) {
                combos.add(c);
                suppressed.addAll(c.suppresses());
            }
        }
        return new Match(combos, suppressed);
    }

    public static boolean isSuppressed(Set<Handicap> owned, Handicap d) {
        for (Combo c : COMBOS.values()) {
            if (c.suppresses().contains(d) && c.matches(owned)) {
                return true;
            }
        }
        return false;
    }

    public static void init() {
        register(new Combo("zero_sum", Set.of("featherweight", "heavyweight"), Set.of("featherweight", "heavyweight")));
        register(new Combo("silence", Set.of("deaf", "hyperacusis"), Set.of("hyperacusis")));
        register(new FireStarter());
    }
}
