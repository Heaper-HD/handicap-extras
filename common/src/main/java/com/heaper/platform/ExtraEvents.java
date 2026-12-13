package com.heaper.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public final class ExtraEvents {
    public interface Disconnect { void onDisconnect(ServerPlayer player, MinecraftServer server); }
    public interface Respawn { void onRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive); }
    public interface EntityLoad { void onLoad(Entity entity, ServerLevel level); }
    public interface AfterDamage { void onDamage(LivingEntity entity, DamageSource source, float baseDamage, float damageTaken, boolean blocked); }
    public interface AfterDeath { void onDeath(LivingEntity entity, DamageSource source); }
    public interface AttackEntity { InteractionResult onAttack(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hit); }
    public interface UseEntity { InteractionResult onUse(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hit); }
    public interface UseItem { InteractionResult onUse(Player player, Level level, InteractionHand hand); }
    public interface AllowChat { boolean allow(ServerPlayer sender, String text); }
    public interface AttackBlock { InteractionResult onAttack(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction); }
    public interface BreakBlock { boolean allow(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity); }
    public interface UseBlock { InteractionResult onUse(Player player, Level level, InteractionHand hand, BlockHitResult hit); }

    public static final Event<Consumer<MinecraftServer>> SERVER_TICK = new Event<>();
    public static final Event<Consumer<MinecraftServer>> SERVER_STOPPING = new Event<>();
    public static final Event<Consumer<MinecraftServer>> SERVER_STOPPED = new Event<>();
    public static final Event<Disconnect> PLAYER_DISCONNECT = new Event<>();
    public static final Event<Respawn> PLAYER_RESPAWN = new Event<>();
    public static final Event<EntityLoad> ENTITY_LOAD = new Event<>();
    public static final Event<AfterDamage> AFTER_DAMAGE = new Event<>();
    public static final Event<AfterDeath> AFTER_DEATH = new Event<>();
    public static final Event<AttackEntity> ATTACK_ENTITY = new Event<>();
    public static final Event<UseEntity> USE_ENTITY = new Event<>();
    public static final Event<UseItem> USE_ITEM = new Event<>();
    public static final Event<AllowChat> ALLOW_CHAT = new Event<>();
    public static final Event<AttackBlock> ATTACK_BLOCK = new Event<>();
    public static final Event<BreakBlock> BREAK_BLOCK = new Event<>();
    public static final Event<UseBlock> USE_BLOCK = new Event<>();

    private ExtraEvents() {}

    public static void serverTick(MinecraftServer s) { SERVER_TICK.listeners().forEach(l -> l.accept(s)); }
    public static void serverStopping(MinecraftServer s) { SERVER_STOPPING.listeners().forEach(l -> l.accept(s)); }
    public static void serverStopped(MinecraftServer s) { SERVER_STOPPED.listeners().forEach(l -> l.accept(s)); }
    public static void disconnect(ServerPlayer p, MinecraftServer s) { PLAYER_DISCONNECT.listeners().forEach(l -> l.onDisconnect(p, s)); }
    public static void respawn(ServerPlayer o, ServerPlayer n, boolean alive) { PLAYER_RESPAWN.listeners().forEach(l -> l.onRespawn(o, n, alive)); }
    public static void entityLoad(Entity e, ServerLevel lvl) { ENTITY_LOAD.listeners().forEach(l -> l.onLoad(e, lvl)); }
    public static void afterDamage(LivingEntity e, DamageSource src, float base, float taken, boolean blocked) {
        AFTER_DAMAGE.listeners().forEach(l -> l.onDamage(e, src, base, taken, blocked));
    }
    public static void afterDeath(LivingEntity e, DamageSource src) { AFTER_DEATH.listeners().forEach(l -> l.onDeath(e, src)); }

    public static InteractionResult attackEntity(Player p, Level lvl, InteractionHand h, Entity e, @Nullable EntityHitResult hit) {
        for (AttackEntity l : ATTACK_ENTITY.listeners()) {
            InteractionResult r = l.onAttack(p, lvl, h, e, hit);
            if (r != InteractionResult.PASS) return r;
        }
        return InteractionResult.PASS;
    }

    public static InteractionResult useEntity(Player p, Level lvl, InteractionHand h, Entity e, @Nullable EntityHitResult hit) {
        for (UseEntity l : USE_ENTITY.listeners()) {
            InteractionResult r = l.onUse(p, lvl, h, e, hit);
            if (r != InteractionResult.PASS) return r;
        }
        return InteractionResult.PASS;
    }

    public static InteractionResult useItem(Player p, Level lvl, InteractionHand h) {
        for (UseItem l : USE_ITEM.listeners()) {
            InteractionResult r = l.onUse(p, lvl, h);
            if (r != InteractionResult.PASS) return r;
        }
        return InteractionResult.PASS;
    }

    public static boolean allowChat(ServerPlayer sender, String text) {
        for (AllowChat l : ALLOW_CHAT.listeners()) {
            if (!l.allow(sender, text)) return false;
        }
        return true;
    }

    public static InteractionResult attackBlock(Player p, Level lvl, InteractionHand h, BlockPos pos, Direction dir) {
        for (AttackBlock l : ATTACK_BLOCK.listeners()) {
            InteractionResult r = l.onAttack(p, lvl, h, pos, dir);
            if (r != InteractionResult.PASS) return r;
        }
        return InteractionResult.PASS;
    }

    public static boolean breakBlock(Level lvl, Player p, BlockPos pos, BlockState state, @Nullable BlockEntity be) {
        for (BreakBlock l : BREAK_BLOCK.listeners()) {
            if (!l.allow(lvl, p, pos, state, be)) return false;
        }
        return true;
    }

    public static InteractionResult useBlock(Player p, Level lvl, InteractionHand h, BlockHitResult hit) {
        for (UseBlock l : USE_BLOCK.listeners()) {
            InteractionResult r = l.onUse(p, lvl, h, hit);
            if (r != InteractionResult.PASS) return r;
        }
        return InteractionResult.PASS;
    }
}
