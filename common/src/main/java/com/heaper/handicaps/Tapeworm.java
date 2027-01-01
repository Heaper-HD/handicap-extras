package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicap;
import com.heaper.handicap.ExtraHandicapTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Tapeworm extends ExtraHandicap {
    private static final float SATURATION_STOLE = 0.5f;
    private static final int STARVE_THRESHOLD = 6;
    private static final int STARVE_INTERVAL = 4;
    private static final float DAMAGE = 1f;

    private final Map<UUID, Integer> timer = new HashMap<>();

    public Tapeworm() {
        super(ExtraHandicapTypes.TAPEWORM);
    }

    @Override
    public void onConsume(ServerPlayer p, ItemStack item) {
        FoodProperties food = item.get(DataComponents.FOOD);
        if (food == null) {
            return;
        }
        FoodData data = p.getFoodData();
        data.setSaturation(Math.max(0f, data.getSaturationLevel() - food.saturation() * SATURATION_STOLE));
    }

    private static boolean mayStarve(ServerPlayer p) {
        return switch (p.level().getDifficulty()) {
            case HARD -> true;
            case NORMAL -> p.getHealth() > 1f;
            case EASY -> p.getHealth() > 10f;
            default -> false;
        };
    }

    @Override
    public void onTick(ServerPlayer p) {
        if (p.isCreative() || p.isSpectator() || p.getFoodData().getFoodLevel() > STARVE_THRESHOLD) {
            timer.remove(p.getUUID());
            return;
        }
        int t = timer.merge(p.getUUID(), 1, Integer::sum);
        if (t % STARVE_INTERVAL == 0 && mayStarve(p)) {
            p.hurtServer((ServerLevel) p.level(), p.damageSources().starve(), DAMAGE);
        }
    }

    @Override
    public void onRemove(ServerPlayer p) {
        timer.remove(p.getUUID());
    }

    @Override
    public void forget(UUID player) {
        timer.remove(player);
    }
}
