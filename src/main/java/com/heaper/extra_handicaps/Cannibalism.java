package com.heaper.extra_handicaps;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.heaper.ExtraHandicap;
import com.heaper.HandicapExtras;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;

import java.util.*;

public class Cannibalism extends ExtraHandicap {
    public static final AttachmentType<List<String>> GIVEN_LIMBS = AttachmentRegistry.create(
            HandicapExtras.id("cannibal_limbs"),
            builder -> builder.persistent(Codec.STRING.listOf()).initializer(List::of));

    private static final int HIT_TICKS = 10;
    private static final int HITS = 3;
    private static final int HOLD_GAP = 8;
    private static final float LIMB_CHANCE = 0.3f;
    private static final String[] LIMBS = {"amputated_leg", "amputated_offhand"};

    private static final int MIN_UNTIL = 300;
    private static final int MAX_UNTIL = 900;
    private static final int STAGE_SECONDS = 60;

    private static final class Feeding {
        final int targetId;
        final int start;
        int last;
        int hits;

        Feeding(int targetId, int now) {
            this.targetId = targetId;
            this.start = now;
            this.last = now;
        }
    }

    private final Map<UUID, Feeding> feeding = new HashMap<>();
    private final Map<UUID, Integer> untilCraving = new HashMap<>();
    private final Map<UUID, Integer> craving = new HashMap<>();

    public Cannibalism() {
        super("cannibalism");
    }

    private static int rollUntil (ServerPlayer p) {
        return MIN_UNTIL + p.getRandom().nextInt(MAX_UNTIL - MIN_UNTIL + 1);
    }

    @Override
    public void registerEvents() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() || hand != InteractionHand.MAIN_HAND
                    || !(player instanceof ServerPlayer sp) || !has(sp)
                    || !sp.isShiftKeyDown() || !sp.getMainHandItem().isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!(entity instanceof Player || entity instanceof Villager) || !(entity instanceof LivingEntity target) || !target.isAlive()) {
                return InteractionResult.PASS;
            }
            bite(sp, target);
            return InteractionResult.SUCCESS;
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (alive) {
                return;
            }
            List<String> given = oldPlayer.getAttached(GIVEN_LIMBS);
            if (given == null) {
                return;
            }
            for (String id : given) {
                Handicap h = Handicap.byId(id);
                if (h != null) {
                    HandicapManager.remove(newPlayer, h, false);
                }
            }
        });
    }

    private void bite(ServerPlayer sp, LivingEntity target) {
        if (target instanceof Player victim && !sp.canHarmPlayer(victim)) {
            return;
        }
        int now = sp.level().getServer().getTickCount();
        Feeding f = feeding.get(sp.getUUID());
        if (f != null && f.targetId == target.getId() && f.last == now) {
            return;
        }
        if (f == null || f.targetId != target.getId() || now - f.last > HOLD_GAP) {
            f = new Feeding(target.getId(), now);
            feeding.put(sp.getUUID(), f);
        }
        f.last = now;

        ServerLevel level = (ServerLevel) sp.level();
        int due = Math.min(HITS, (now - f.start) / HIT_TICKS);
        while (f.hits < due) {
            f.hits++;
            target.hurtServer(level, sp.damageSources().playerAttack(sp), 1f);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GENERIC_EAT,
                    SoundSource.PLAYERS, 1f, 0.8f + sp.getRandom().nextFloat() * 0.4f);
        }
        if (f.hits >= HITS) {
            feeding.remove(sp.getUUID());
            finish(sp, target);
        }
    }

    private void finish(ServerPlayer sp, LivingEntity target) {
        sp.getFoodData().eat(8, 0.8f);
        craving.remove(sp.getUUID());
        untilCraving.put(sp.getUUID(), rollUntil(sp));
        overlay(sp, "That... hit the spot.");

        if (target instanceof ServerPlayer victim && sp.getRandom().nextFloat() < LIMB_CHANCE) {
            takeLimb(victim);
        }
    }
    
    private void takeLimb(ServerPlayer victim) {
        List<Handicap> options = new ArrayList<>();
        for (String id : LIMBS) {
            Handicap h = Handicap.byId(id);
            if (h != null && !has(victim, h)) {
                options.add(h);
            }
        }
        if (options.isEmpty()) {
            return;
        }
        Handicap lost = options.get(victim.getRandom().nextInt(options.size()));
        HandicapManager.give(victim, lost, true);

        List<String> given = new ArrayList<>(victim.getAttachedOrElse(GIVEN_LIMBS, List.of()));
        given.add(lost.id);
        victim.setAttached(GIVEN_LIMBS, List.copyOf(given));
    }

    @Override
    public void onTick(ServerPlayer p) {
        UUID id = p.getUUID();
        Integer c = craving.get(id);

        if (c == null) {
            int left = untilCraving.computeIfAbsent(id, k -> rollUntil(p)) - 1;
            if (left > 0) {
                untilCraving.put(id, left);
            } else {
                untilCraving.remove(id);
                craving.put(id, 0);
                overlay(p, "You crave... something you shouldn't.");
            }
            return;
        }

        craving.put(id, c + 1);
        int stage = Math.min(2, c / STAGE_SECONDS);
        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, stage, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, stage, false, false, true));
    }

    @Override
    public void onRemove(ServerPlayer p) {
        forget(p.getUUID());
    }

    @Override
    public void forget(UUID player) {
        feeding.remove(player);
        untilCraving.remove(player);
        craving.remove(player);
    }
}
