package com.heaper.client.handicap;

import com.handicap.Handicap;
import com.heaper.client.handicaps.*;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExtraClientHandicaps {
    private static final Map<Handicap, ExtraClientHandicap> BY_HANDICAP = new LinkedHashMap<>();

    public static final AcrophobiaClient ACROPHOBIA = register(new AcrophobiaClient());
    public static final AgoraphobiaClient AGORAPHOBIA = register(new AgoraphobiaClient());
    public static final AlektorophobiaClient ALEKTOROPHOBIA = register(new AlektorophobiaClient());
    public static final AquaphobiaClient AQUAPHOBIA = register(new AquaphobiaClient());
    public static final ArachnophobiaClient ARACHNOPHOBIA = register(new ArachnophobiaClient());
    public static final ArthritisClient ARTHRITIS = register(new ArthritisClient());
    public static final BathophobiaClient BATHOPHOBIA = register(new BathophobiaClient());
    public static final EchopraxiaClient ECHOPRAXIA = register(new EchopraxiaClient());
    public static final HyperacusisClient HYPERACUSIS = register(new HyperacusisClient());
    public static final OmbrophobiaClient OMBROPHOBIA = register(new OmbrophobiaClient());
    public static final PhotophobiaClient PHOTOPHOBIA = register(new PhotophobiaClient());
    public static final PyrophobiaClient PYROPHOBIA = register(new PyrophobiaClient());
    public static final SeparationAnxietyClient SEPARATION_ANXIETY = register(new SeparationAnxietyClient());
    public static final SocialAnxietyClient SOCIAL_ANXIETY = register(new SocialAnxietyClient());
    public static final StageFrightClient STAGE_FRIGHT = register(new StageFrightClient());
    public static final SynesthesiaClient SYNESTHESIA = register(new SynesthesiaClient());
    public static final ThalassophobiaClient THALASSOPHOBIA = register(new ThalassophobiaClient());

    private static boolean frozen = false;

    private ExtraClientHandicaps() {}

    private static <T extends ExtraClientHandicap> T register(T h) {
        if (frozen) {
            throw new IllegalStateException("Client handicap registry is frozen");
        }
        if (BY_HANDICAP.putIfAbsent(h.handicap(), h) != null) {
            throw new IllegalStateException("Client handicap '" + h.id() + "' was already registered.");
        }
        return h;
    }

    public static ExtraClientHandicap get(Handicap d) {
        return BY_HANDICAP.get(d);
    }

    public static Collection<ExtraClientHandicap> all() {
        return Collections.unmodifiableCollection(BY_HANDICAP.values());
    }

    public static void init() {
        frozen = true;
    }
}
