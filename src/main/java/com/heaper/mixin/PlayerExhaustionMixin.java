package com.heaper.mixin;

import com.heaper.extra_handicaps.Metabolism;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public class PlayerExhaustionMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float handicap_extras$metabolism(float exhaustion) {
        return exhaustion * Metabolism.exhaustionScale((Player) (Object) this);
    }
}
