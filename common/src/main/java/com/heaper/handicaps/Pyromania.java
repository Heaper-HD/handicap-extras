package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.platform.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.BiConsumer;

public class Pyromania extends ExtraHandicap {
    private static final float CHANCE = 0.08f;
    private static final double REACH = 4.5;

    public static final Event<BiConsumer<ServerPlayer, BlockPos>> FIRE_STARTED = new Event<>();

    public Pyromania() {
        super(ExtraHandicapTypes.PYROMANIA);
    }

    private static boolean isFireStarter(ItemStack stack) {
        return stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE);
    }

    @Override
    public void onTick(ServerPlayer p) {
        InteractionHand hand = isFireStarter(p.getMainHandItem()) ? InteractionHand.MAIN_HAND
                : isFireStarter(p.getOffhandItem()) ? InteractionHand.OFF_HAND : null;
        if (hand == null || p.isSpectator() | p.getRandom().nextFloat() >= CHANCE) {
            return;
        }
        ItemStack stack = p.getItemInHand(hand);
        ServerLevel level = p.level();

        BlockPos target;
        Direction face;
        HitResult hit = p.pick(REACH, 1f, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            face = blockHit.getDirection();
            target = blockHit.getBlockPos().relative(face);
        } else {
            face = Direction.UP;
            target = p.blockPosition().offset(p.getRandom().nextInt(5) - 2, 0, p.getRandom().nextInt(5) - 2);
        }

        if (!level.isEmptyBlock(target) || !BaseFireBlock.canBePlacedAt(level, target, face)
                || !p.mayUseItemAt(target, face, stack)) {
            return;
        }

        level.setBlock(target, BaseFireBlock.getState(level, target), Block.UPDATE_ALL_IMMEDIATE);
        if (stack.is(Items.FLINT_AND_STEEL)) {
            level.playSound(null, target, SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1f, 0.8f + p.getRandom().nextFloat() * 0.4f);
            stack.hurtAndBreak(1, p, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        } else {
            level.playSound(null, target, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1f, 0.8f + p.getRandom().nextFloat() * 0.4f);
            stack.consume(1, p);
        }
        overlay(p, "You couldn't resist...");
        for (BiConsumer<ServerPlayer, BlockPos> l : FIRE_STARTED.listeners()) {
            l.accept(p, target);
        }
    }
}
