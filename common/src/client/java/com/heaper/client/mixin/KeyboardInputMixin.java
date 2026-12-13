package com.heaper.client.mixin;

import com.heaper.client.EchoInput;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void handicap_extras$echo(CallbackInfo ci) {
        if (!EchoInput.jump && !EchoInput.shift) {
            return;
        }
        ClientInput self = (ClientInput) (Object) this;
        Input k = self.keyPresses;
        self.keyPresses = new Input(k.forward(), k.backward(), k.left(), k.right(),
                k.jump() || EchoInput.jump, k.shift() || EchoInput.shift, k.sprint());
        EchoInput.jump = false;
    }
}
