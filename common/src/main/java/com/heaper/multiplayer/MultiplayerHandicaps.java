package com.heaper.multiplayer;

import com.handicap.Handicap;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class MultiplayerHandicaps {
    private static final List<String> IDS = List.of(
            "broken_telephone", "echolalia", "aphasia", "selective_mutism", "paranoia",
            "conjoined", "cant_feed_yourself", "compulsive_gifting", "contagious_cold", "germaphobia",
            "hemophobia", "sympathetic_pain", "social_anxiety", "loud_snoring", "sleep_talking");

    private static Set<Handicap> cache;

    private MultiplayerHandicaps() {}

    public static Set<Handicap> all() {
        if (cache == null) {
            EnumSet<Handicap> set = EnumSet.noneOf(Handicap.class);
            for (String id : IDS) {
                Handicap d = Handicap.byId(id);
                if (d == null) {
                    throw new IllegalStateException("Unknown multiplayer handicap id: " + d);
                }
                set.add(d);
            }
            cache = Collections.unmodifiableSet(set);
        }
        return cache;
    }
}
