package com.heaper.mixin;

import com.handicap.Handicap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Handicap.class)
public enum HandicapsMixin {
    // TODO(overlap): handicaps that overlap with the base Handicap mod, revisit before 1.0
    //
    // Strong overlap (same feel in play):
    // - NightTerrors vs Handicap SLEEP_APNEA: both wake you up at random; Sleep Apnea also slow you.
    // - Arachnophobia vs Handicap MONSTER_PHOBIA: spiders are monsters, both slow + weaken nearby.
    // - RestlessLegs vs Handicap JUMP_CURSE: both make you jump on your own.
    //
    // Minor overlap (probably fine, only stacks oddly):
    // - Dyscalculia, MirrorText vs handicap DYSLEXIA: Dyslexia already scrambles words and numbers.
    // - Heavyweight vs Handicap BRITTLE_BONES: both make falls hurt more.
    // - Allergy vs Handicap POLLEN_ALLERGY + SNEEZING: yours is the general, random-trigger version.
    SEPARATION_ANXIETY("separation_anxiety"),
    GIGANTISM("gigantism"),
    MOTION_SICKNESS("motion_sickness"),
    AGORAPHOBIA("agoraphobia"),
    NYCTOPHOBIA("nyctophobia"),
    SUN_ALLERGY("sun_allergy"),
    ACROPHOBIA("acrophobia"),
    AQUAPHOBIA("aquaphobia"),
    HYPERPHAGIA("hyperphagia"),
    PHOTOPHOBIA("photophobia"),
    PYROPHOBIA("pyrophobia"),
    HEMOPHILIA("hemophilia"),
    PICKY_EATER("picky_eater"),
    SOCIAL_ANXIETY("social_anxiety"),
    HEMOPHOBIA("hemophobia"),
    LOUD_SNORING("loud_snoring"),
    ALLERGY("allergy"),
    STUTTER("stutter"),
    FOREING_ACCENT("foreign_accent"),
    ECHOLALIA("echolalia"),
    APHASIA("aphasia"),
    BROKEN_TELEPHONE("broken_telephone"),
    COMPULSIVE_GIFTING("compulsive_gifting"),
    SYMPATHETIC_PAIN("sympathetic_pain"),
    CANT_FEED_YOURSELF("cant_feed_yourself"),
    HYPORTHERMIA("hypothermia"),
    GERMAPHOBIA("germaphobia"),
    FEATHERWEIGHT("featherweight"),
    HEAVYWEIGHT("heavyweight"),
    CONTAGIOUS_CLD("contagious_cold"),
    CONJOINED("conjoined"),
    DYSCALCULIA("dyscalculia"),
    NO_SENSE_OF_DIRECTION("no_sense_of_direction"),
    HIPPOPOTOMONSTROSESQUIPPEDALIOPHOBIA("hippopotomonstrosesquippedaliophobia"),
    BAD_BACK("bad_back"),
    NIGHT_TERRORS("night_terrors"),
    STAGE_FRIGHT("stage_fright"),
    PARANOIA("paranoia"),
    SELECTIVE_MUTISM("selective_mutism"),
    ANEMIA("anemia"),
    HEAVY_HANDED("heavy_handed"),
    HEAVY_SLEEPER("heavy_sleeper"),
    HOARDING_DISORDER("hoarding_disorder"),
    SLEEP_TALKING("sleep_talking"),
    PICA("pica"),
    AMNESIA("amnesia"),
    MIRROR_WRITTING("mirror_writing"),
    RESTLESS_LEGS("restless_legs"),
    THALASSOPHOBIA("thalassophobia"),
    SYNESTHESIA("synesthesia"),
    ALEKTOROPHOBIA("alektorophobia"),
    ARACHNOPHOBIA("arachnophobia"),
    OMBROPHOBIA("ombrophobia"),
    BATHOPHOBIA("bathophobia"),
    HAPHEPHOBIA("haphephobia"),
    HYPERACUSIS("hyperacusis"),
    PYROMANIA("pyromania"),
    ECHOPRAXIA("echopraxia"),
    PROCRASTINATION("procrastination"),
    BIPOLARITY("bipolarity"),
    CANNIBALISM("cannibalism"),
    FAST_METABOLISM("fast_metabolism"),
    SLOW_METABOLISM("slow_metabolism"),
    TAPEWORM("tapeworm");

    @Shadow
    HandicapsMixin(String id) {
    }
}
