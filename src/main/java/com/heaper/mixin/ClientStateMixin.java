package com.heaper.mixin;

import com.handicap.Handicap;
import com.handicap.client.ClientState;
import com.heaper.network.ExtraMask;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientState.class)
public class ClientStateMixin {
    @Inject(method = "has", at = @At("HEAD"), cancellable = true)
    private static void handicap_extras$hasExtra(Handicap d, CallbackInfoReturnable<Boolean> cir) {
        if (d.ordinal() >= ExtraMask.BASE) {
            cir.setReturnValue(ExtraMask.has(d));
        }
    }

    @Inject(method = "disabled", at = @At("HEAD"), cancellable = true)
    private static void handicap_extras$disableExtra(Handicap d, CallbackInfoReturnable<Boolean> cir) {
        if (d.ordinal() >= ExtraMask.BASE) {
            cir.setReturnValue(ExtraMask.disabled(d));
        }
    }

    @Inject(method = "reset", at = @At("TAIL"))
    private static void handicap_extra$resetExtra(CallbackInfo ci) {
        ExtraMask.reset();
    }
}
