package com.heaper.handicap;

import com.handicap.Handicap;
import com.heaper.handicaps.*;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExtraHandicaps {
    private static final Map<Handicap, ExtraHandicap> BY_HANDICAP = new LinkedHashMap<>();

    public static final Acrophobia ACROPHOBIA = register(new Acrophobia());
    public static final Agoraphobia AGORAPHOBIA = register(new Agoraphobia());
    public static final Alektorophobia ALEKTOROPHOBIA = register(new Alektorophobia());
    public static final Allergy ALLERGY = register(new Allergy());
    public static final Amnesia AMNESIA = register(new Amnesia());
    public static final Anemia ANEMIA = register(new Anemia());
    public static final Aphasia APHASIA = register(new Aphasia());
    public static final Aquaphobia AQUAPHOBIA = register(new Aquaphobia());
    public static final Arachnophobia ARACHNOPHOBIA = register(new Arachnophobia());
    public static final Arthritis ARTHRITIS = register(new Arthritis());
    public static final BadBack BAD_BACK = register(new BadBack());
    public static final Bathophobia BATHOPHOBIA = register(new Bathophobia());
    public static final Bipolarity BIPOLARITY = register(new Bipolarity());
    public static final BrokenTelephone BROKEN_TELEPHONE = register(new BrokenTelephone());
    public static final Cannibalism CANNIBALISM = register(new Cannibalism());
    public static final CantFeedYourself CANT_FEED_YOURSELF = register(new CantFeedYourself());
    public static final CompulsiveGifting COMPULSIVE_GIFTING = register(new CompulsiveGifting());
    public static final Conjoined CONJOINED = register(new Conjoined());
    public static final ContagiousCold CONTAGIOUS_COLD = register(new ContagiousCold());
    public static final Echolalia ECHOLALIA = register(new Echolalia());
    public static final FastMetabolism FAST_METABOLISM = register(new FastMetabolism());
    public static final Featherweight FEATHERWEIGHT = register(new Featherweight());
    public static final ForeignAccent FOREIGN_ACCENT = register(new ForeignAccent());
    public static final Germaphobia GERMAPHOBIA = register(new Germaphobia());
    public static final Gigantism GIGANTISM = register(new Gigantism());
    public static final Haphephobia HAPHEPHOBIA = register(new Haphephobia());
    public static final HeavyHanded HEAVY_HANDED = register(new HeavyHanded());
    public static final HeavySleeper HEAVY_SLEEPER = register(new HeavySleeper());
    public static final Heavyweight HEAVYWEIGHT = register(new Heavyweight());
    public static final Hemophilia HEMOPHILIA = register(new Hemophilia());
    public static final Hemophobia HEMOPHOBIA = register(new Hemophobia());
    public static final Hippopotomonstrosesquippedaliophobia HIPPOPOTOMONSTROSESQUIPPEDALIOPHOBIA = register(new Hippopotomonstrosesquippedaliophobia());
    public static final HoardingDisorder HOARDING_DISORDER = register(new HoardingDisorder());
    public static final Hyperphagia HYPERPHAGIA = register(new Hyperphagia());
    public static final Hypothermia HYPOTHERMIA = register(new Hypothermia());
    public static final LoudSnoring LOUD_SNORING = register(new LoudSnoring());
    public static final MotionSickness MOTION_SICKNESS = register(new MotionSickness());
    public static final Narcolepsy NARCOLEPSY = register(new Narcolepsy());
    public static final NightTerrors NIGHT_TERRORS = register(new NightTerrors());
    public static final Nyctophobia NYCTOPHOBIA = register(new Nyctophobia());
    public static final Ombrophobia OMBROPHOBIA = register(new Ombrophobia());
    public static final Paranoia PARANOIA = register(new Paranoia());
    public static final Photophobia PHOTOPHOBIA = register(new Photophobia());
    public static final Pica PICA = register(new Pica());
    public static final PickyEater PICKY_EATER = register(new PickyEater());
    public static final Pyromania PYROMANIA = register(new Pyromania());
    public static final Pyrophobia PYROPHOBIA = register(new Pyrophobia());
    public static final RestlessLegs RESTLESS_LEGS = register(new RestlessLegs());
    public static final SelectiveMutism SELECTIVE_MUTISM = register(new SelectiveMutism());
    public static final SeparationAnxiety SEPARATION_ANXIETY = register(new SeparationAnxiety());
    public static final SleepTalking SLEEP_TALKING = register(new SleepTalking());
    public static final SlowMetabolism SLOW_METABOLISM = register(new SlowMetabolism());
    public static final SocialAnxiety SOCIAL_ANXIETY = register(new SocialAnxiety());
    public static final StageFright STAGE_FRIGHT = register(new StageFright());
    public static final Stutter STUTTER = register(new Stutter());
    public static final SunAllergy SUN_ALLERGY = register(new SunAllergy());
    public static final SympatheticPain SYMPATHETIC_PAIN = register(new SympatheticPain());
    public static final Tapeworm TAPEWORM = register(new Tapeworm());

    private static boolean frozen = false;

    private ExtraHandicaps() {}

    private static<T extends ExtraHandicap> T register(T h) {
        if (frozen) {
            throw new IllegalStateException("Handicap registry is frozen");
        }
        if (BY_HANDICAP.putIfAbsent(h.handicap(), h) != null) {
            throw new IllegalStateException("Handicap '" + h.id() + "' was already registered.");
        }
        h.registerEvents();
        return h;
    }

    public static ExtraHandicap get(Handicap d) {
        return BY_HANDICAP.get(d);
    }

    public static Collection<ExtraHandicap> all() {
        return Collections.unmodifiableCollection(BY_HANDICAP.values());
    }

    public static void init() {
        frozen = true;
    }
}
