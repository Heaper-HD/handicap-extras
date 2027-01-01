package com.heaper.mixin;

import com.handicap.Handicap;
import com.handicap.HandicapConfig;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.multiplayer.MultiplayerHandicaps;
import com.heaper.multiplayer.MultiplayerSetting;
import com.heaper.combo.ComboAnnouncer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandicapManager.class)
public abstract class HandicapManagerMixin {
    @Inject(method = "onServerStarted", at = @At("TAIL"))
    private static void handicap_extras$initMultiplayer(MinecraftServer server, CallbackInfo ci) {
        MultiplayerSetting.onServerStarted(server);
    }

    @Inject(method = "onPlayerJoin", at = @At("TAIL"))
    private static void handicap_extras$autoMultiplayer(ServerPlayer player, CallbackInfo ci) {
        MultiplayerSetting.onPlayerJoin(player);
    }

    @Inject(method = "applySetting", at = @At("HEAD"), cancellable = true)
    private static void handicap_extras$multiplayerSetting(ServerPlayer p, String key, int value, CallbackInfo ci) {
        if (!key.equals(MultiplayerSetting.KEY)) {
            return;
        }
        ci.cancel();
        if (HandicapManager.state() != null && HandicapConfig.allows(p.createCommandSourceStack())) {
            MultiplayerSetting.setByPlayer(p.level().getServer(), value == 1);
        }
    }

    @WrapOperation(method = "giveRandom", at = @At(value = "INVOKE",
            target = "Lcom/handicap/HandicapState;isDisabled(Lcom/handicap/Handicap;)Z"))
    private static boolean handicap_extras$skipMultiplayer(HandicapState state, Handicap d, Operation<Boolean> original,
                                                           @Local(argsOnly = true) ServerPlayer p) {
        return original.call(state, d)
                || (MultiplayerHandicaps.all().contains(d) && !MultiplayerSetting.enabled(p.level().getServer()));
    }

    @Inject(method = "announce", at = @At("TAIL"))
    private static void handicap_extras$noteAnnounce(ServerPlayer p, Component message, CallbackInfo ci) {
        ComboAnnouncer.noteAnnouncement(p);
    }
}
