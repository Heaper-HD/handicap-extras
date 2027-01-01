package com.heaper.mixin;

import com.handicap.HandicapManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;
import java.util.UUID;

@Mixin(HandicapManager.class)
public interface HandicapManagerAccessor {
    @Accessor("RUNTIME")
    static Map<UUID, ?> handicap_extras$runtime() {
        throw new AssertionError();
    }

    @Invoker("announce")
    static void handicap_extras$announce(ServerPlayer p, Component message) {
        throw new AssertionError();
    }
}
