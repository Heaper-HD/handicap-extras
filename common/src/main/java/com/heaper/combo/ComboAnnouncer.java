package com.heaper.combo;

import com.handicap.HandicapContent;
import com.heaper.mixin.HandicapManagerAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import java.util.*;

public final class ComboAnnouncer {
    private static final int GAP_TICKS = 60;
    private static final float PITCH = 1.4f;

    private static final Map<UUID, Integer> LAST = new HashMap<>();
    private static final Map<UUID, Deque<Combo>> PENDING = new HashMap<>();

    private ComboAnnouncer() {}

    public static void noteAnnouncement(ServerPlayer p) {
        LAST.put(p.getUUID(), p.level().getServer().getTickCount());
    }

    public static void queue(ServerPlayer p, Combo combo) {
        PENDING.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>()).add(combo);
    }

    public static void tick(MinecraftServer server) {
        if (PENDING.isEmpty()) {
            return;
        }
        int now = server.getTickCount();
        Iterator<Map.Entry<UUID, Deque<Combo>>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Deque<Combo>> entry = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(entry.getKey());
            if (p == null) {
                it.remove();
                continue;
            }
            Integer last = LAST.get(entry.getKey());
            if (last != null && now - last < GAP_TICKS) {
                continue;
            }
            Combo combo = entry.getValue().poll();
            if (combo != null & combo.has(p)) {
                announce(p, combo);
            }
            if (entry.getValue().isEmpty()) {
                it.remove();
            }
        }
    }

    private static void announce(ServerPlayer p, Combo combo) {
        HandicapManagerAccessor.handicap_extras$announce(p, Component.translatable("handicap_extras.combo." + combo.id())
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        SoundEvent sound = HandicapContent.newHandicapSound();
        if (sound != null) {
            p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                    SoundSource.UI, p.getX(), p.getEyeY(), p.getZ(), 0.6f, PITCH, p.getRandom().nextLong()));
        }
    }

    public static void forget(UUID player) {
        LAST.remove(player);
        PENDING.remove(player);
    }

    public static void clear() {
        LAST.clear();
        PENDING.clear();
    }
}
