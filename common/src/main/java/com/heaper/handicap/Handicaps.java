package com.heaper.handicap;

import com.handicap.Handicap;

public final class Handicaps {
    private Handicaps() {}

    public static Handicap require(String id) {
        Handicap d = Handicap.byId(id);
        if (d == null) {
            throw new IllegalStateException("No handicap enum constant with id '" + id
                    + "'. Is it declared in HandicapsMixin with the same id?");
        }
        return d;
    }
}
