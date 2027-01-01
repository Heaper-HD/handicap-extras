package com.heaper.mixin;

import com.handicap.Handicap;
import com.heaper.handicap.HandicapCheck;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class ProcrastinationSlotMixin {
    @Unique private static final long DELAY_MS = 3000;
    @Unique private ItemStack handicap_extras$lastResult = ItemStack.EMPTY;
    @Unique private long handicap_extras$since = 0;

    @Shadow public abstract ItemStack getItem();

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void handicap_extras$procrastinate(Player player, CallbackInfoReturnable<Boolean> cir) {
        Slot self = (Slot) (Object) this;
        if (!(self instanceof ResultSlot) && !(self instanceof FurnaceResultSlot)) {
            return;
        }

        ItemStack current = getItem();
        long now = System.currentTimeMillis();
        if (!ItemStack.isSameItemSameComponents(current, handicap_extras$lastResult)) {
            handicap_extras$lastResult = current.copy();
            handicap_extras$since = now;
        }

        if (!current.isEmpty() && now - handicap_extras$since < DELAY_MS
        && HandicapCheck.has(player, Handicap.byId("procrastination"))) {
            cir.setReturnValue(false);
        }
    }
}
