package com.heaper.handicaps;

import com.handicap.Handicap;
import com.handicap.client.ClientState;
import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.network.BipolarityPayload;
import com.heaper.platform.ExtraEvents;
import com.heaper.platform.Services;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.SwingAnimation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Bipolarity extends ExtraHandicap {
    private static final int MIN_PHASE = 180;
    private static final int MAX_PHASE = 360;
    private static final float SECOND_CHANCE = 0.3f;
    private static final float AGGRO_CHANCE = 0.25f;
    private static final double AGGRO_REACH = 3.0;

    public static volatile Phase clientPhase = Phase.NORMAL;

    public enum Combat { NONE, PASSIVE, AGGRESSIVE }
    public enum Diet { NONE, VEGETARIAN, CARNIVORE }

    public record Phase(Combat combat, Diet diet) {
        public static final Phase NORMAL = new Phase(Combat.NONE, Diet.NONE);
    }

    private static final class State {
        Phase phase = Phase.NORMAL;
        int secondsLeft = 0;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    public Bipolarity() {
        super(ExtraHandicapTypes.BIPOLARITY);
    }

    public static Phase phase(UUID id) {
        State s = STATES.get(id);
        return s == null ? Phase.NORMAL : s.phase;
    }

    private static Phase roll(RandomSource r, Phase previous) {
        Phase next;
        do {
            Combat c = Combat.NONE;
            Diet d = Diet.NONE;
            switch (r.nextInt(5)) {
                case 1 -> c = Combat.PASSIVE;
                case 2 -> c = Combat.AGGRESSIVE;
                case 3 -> d = Diet.VEGETARIAN;
                case 4 -> d = Diet.CARNIVORE;
                default -> {}
            }
            boolean single = c != Combat.NONE || d != Diet.NONE;
            if (single && r.nextFloat() < SECOND_CHANCE) {
                if (c != Combat.NONE) {
                    d = r.nextBoolean() ? Diet.VEGETARIAN : Diet.CARNIVORE;
                } else {
                    c = r.nextBoolean() ? Combat.PASSIVE : Combat.AGGRESSIVE;
                }
            }
            next = new Phase(c, d);
        } while (next.equals(previous));
        return next;
    }

    @Override
    public void onTick(ServerPlayer p) {
        State s = STATES.computeIfAbsent(p.getUUID(), id -> new State());
        if (--s.secondsLeft <= 0) {
            s.phase = roll(p.getRandom(), s.phase);
            s.secondsLeft = MIN_PHASE + p.getRandom().nextInt(MAX_PHASE - MIN_PHASE + 1);
        }
        if (s.phase.combat() == Combat.AGGRESSIVE && p.getRandom().nextFloat() < AGGRO_CHANCE) {
            lashOut(p);
        }
        sync(p, s.phase);
    }

    private static void lashOut(ServerPlayer p) {
        LivingEntity target = null;
        double best = AGGRO_REACH * AGGRO_REACH;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(AGGRO_REACH),
                e -> e != p && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand) && !p.isPassengerOfSameVehicle(e))) {
            double d = e.distanceToSqr(p);
            if (d < best) {
                best = d;
                target = e;
            }
        }
        if (target != null) {
            p.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
            p.attack(target);
        }
    }

    private static boolean isMeat(ItemStack stack) {
        return stack.is(ItemTags.MEAT) || stack.is(ItemTags.FISHES);
    }

    private static boolean isRanged(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem || stack.is(Items.TRIDENT);
    }

    @Override
    public void registerEvents() {
        ExtraEvents.ATTACK_ENTITY.register((player, level, hand, entity, hit) -> {
            if (player instanceof ServerPlayer sp && has(sp) && phase(sp.getUUID()).combat() == Combat.PASSIVE) {
                overlay(sp, "You can't bring yourself to hurt it...");
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        ExtraEvents.USE_ITEM.register((player, level, hand) -> {
            Phase ph;
            if (level.isClientSide()) {
                if (!ClientState.has(Handicap.byId(this.id()))) {
                    return InteractionResult.PASS;
                }
                ph = clientPhase;
            } else {
                if (!(player instanceof ServerPlayer sp) || !has(sp)) {
                    return InteractionResult.PASS;
                }
                ph = phase(sp.getUUID());
            }
            String refusal = refusal(ph, player.getItemInHand(hand));
            if (refusal == null) {
                return InteractionResult.PASS;
            }
            if (level.isClientSide()) {
                player.sendOverlayMessage(Component.literal(refusal));
            }
            else if (player instanceof ServerPlayer sp) {
                overlay(sp, refusal);
            }
            return InteractionResult.FAIL;
        });
    }

    private static void sync(ServerPlayer p, Phase ph) {
        Services.send(p, new BipolarityPayload(ph.combat().ordinal(), ph.diet().ordinal()));
    }

    private static String refusal(Phase ph, ItemStack stack) {
        if (ph.combat() == Combat.PASSIVE && isRanged(stack)) {
            return "You can't bring yourself to hurt anything...";
        }
        if (stack.has(DataComponents.FOOD)) {
            boolean meat = isMeat(stack);
            if (ph.diet() == Diet.VEGETARIAN && meat) {
                return "The thought of meat disgusts you...";
            }
            if (ph.diet() == Diet.CARNIVORE && !meat) {
                return "You only crave meat...";
            }
        }
        return null;
    }

    @Override
    public void onRemove(ServerPlayer p) {
        STATES.remove(p.getUUID());
        sync(p, Phase.NORMAL);
    }

    @Override
    public void forget(UUID player) {
        STATES.remove(player);
    }
}
