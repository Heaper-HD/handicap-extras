package com.heaper.mixin;

import com.handicap.Handicap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Handicap.class)
public class HandicapLimitMixin {
    @ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 128))
    private static int handicap_extras$raiseLimit(int limit) {
        return 192;
    }

    @Inject(method = "bit", at = @At("HEAD"), cancellable = true)
    private void handicap_extras$noSharedBit(CallbackInfoReturnable<Long> cir) {
        if (((Enum<?>) (Object) this).ordinal() >= 128) {
            cir.setReturnValue(0L);
        }
    }
}
