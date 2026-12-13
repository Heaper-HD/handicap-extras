package com.heaper.neoforge;

import com.heaper.platform.ExtraEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class NeoForgeEvents {
    private NeoForgeEvents() {}

    public static void register() {
        IEventBus bus = NeoForge.EVENT_BUS;

        bus.addListener((ServerTickEvent.Post e) -> ExtraEvents.serverTick(e.getServer()));
        bus.addListener((ServerStoppingEvent e) -> ExtraEvents.serverStopping(e.getServer()));
        bus.addListener((ServerStoppedEvent e) -> ExtraEvents.serverStopped(e.getServer()));

        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                ExtraEvents.disconnect(p, p.level().getServer());
            }
        });

        bus.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                ExtraEvents.respawn(p, p, e.isEndConquered());
            }
        });

        bus.addListener((EntityJoinLevelEvent e) -> {
            if (e.getLevel() instanceof ServerLevel level) {
                ExtraEvents.entityLoad(e.getEntity(), level);
            }
        });

        bus.addListener((LivingDamageEvent.Post e) -> {
            if (!e.getEntity().level().isClientSide()) {
                ExtraEvents.afterDamage(e.getEntity(), e.getSource(), e.getOriginalDamage(),
                        e.getInflictedDamage(), e.getBlockedDamage() > 0);
            }
        });

        bus.addListener(EventPriority.LOWEST, (LivingDeathEvent e) -> {
            if (!e.isCanceled() && e.getEntity().level().isClientSide()) {
                ExtraEvents.afterDeath(e.getEntity(), e.getSource());
            }
        });

        bus.addListener((AttackEntityEvent e) -> {
            Player p = e.getEntity();
            if (ExtraEvents.attackEntity(p, p.level(), InteractionHand.MAIN_HAND, e.getTarget(), null) != InteractionResult.PASS) {
                e.setCanceled(true);
            }
        });

        bus.addListener((PlayerInteractEvent.EntityInteract e) -> {
            cancelIf(e, ExtraEvents.useEntity(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget(),
                    new EntityHitResult(e.getTarget())));
        });
        bus.addListener((PlayerInteractEvent.EntityInteract e) -> {
            cancelIf(e, ExtraEvents.useEntity(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget(), null));
        });

        bus.addListener((PlayerInteractEvent.RightClickItem e) -> {
            cancelIf(e, ExtraEvents.useItem(e.getEntity(), e.getLevel(), e.getHand()));
        });

        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            cancelIf(e, ExtraEvents.useBlock(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec()));
        });

        bus.addListener((PlayerInteractEvent.LeftClickBlock e) -> {
            if (e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
                    && ExtraEvents.attackBlock(e.getEntity(), e.getLevel(), e.getHand(), e.getPos(), e.getFace()) != InteractionResult.PASS) {
                e.setCanceled(true);
            }
        });

        bus.addListener((BreakBlockEvent e) -> {
            if (e.getLevel() instanceof Level level
                    && !ExtraEvents.breakBlock(level, e.getPlayer(), e.getPos(), e.getState(), level.getBlockEntity(e.getPos()))) {
                e.setCanceled(true);
            }
        });

        bus.addListener((ServerChatEvent e) -> {
            if (!ExtraEvents.allowChat(e.getPlayer(), e.getRawText())) {
                e.setCanceled(true);
            }
        });
    }
    private static void cancelIf(PlayerInteractEvent e, InteractionResult result) {
        if (result != InteractionResult.PASS && e instanceof ICancellableEvent c) {
            c.setCanceled(true);
            if (e instanceof PlayerInteractEvent.EntityInteract s) s.setCancellationResult(result);
            if (e instanceof PlayerInteractEvent.RightClickItem s) s.setCancellationResult(result);
            if (e instanceof PlayerInteractEvent.RightClickBlock s) s.setCancellationResult(result);
        }
    }
}
