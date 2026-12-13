package com.heaper.fabric;

import com.heaper.platform.ExtraEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.*;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class FabricEvents {
    private FabricEvents() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ExtraEvents::serverTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(ExtraEvents::serverStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(ExtraEvents::serverStopped);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ExtraEvents.disconnect(handler.getPlayer(), server));
        ServerPlayerEvents.AFTER_RESPAWN.register(ExtraEvents::respawn);
        ServerEntityEvents.ENTITY_LOAD.register(ExtraEvents::entityLoad);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ExtraEvents::afterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(ExtraEvents::afterDeath);
        AttackEntityCallback.EVENT.register(ExtraEvents::attackEntity);
        UseEntityCallback.EVENT.register(ExtraEvents::useEntity);
        UseItemCallback.EVENT.register(ExtraEvents::useItem);
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) ->
                ExtraEvents.allowChat(sender, message.signedContent()));
        AttackBlockCallback.EVENT.register(ExtraEvents::attackBlock);
        PlayerBlockBreakEvents.BEFORE.register(ExtraEvents::breakBlock);
        UseBlockCallback.EVENT.register(ExtraEvents::useBlock);
    }
}
