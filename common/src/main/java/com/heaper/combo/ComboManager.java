package com.heaper.combo;

import com.handicap.Handicap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public final class ComboManager {
    private static final List<Combo> COMBOS = new ArrayList<>();
    private static final Map<UUID, Set<String>> ACTIVE = new HashMap<>();

    private ComboManager() {}

    public static void register(Combo combo) {
        COMBOS.add(combo);
        combo.registerEvents();
    }

    public static void tick(ServerPlayer p, Set<Handicap> handicaps) {
        UUID uuid = p.getUUID();
        Set<String> before = ACTIVE.getOrDefault(uuid, Set.of());
        Set<String> now = new HashSet<>();
        for (Combo c : COMBOS) {
            if (c.matches(handicaps)) {
                now.add(c.id());
            }
        }
        for (Combo c : COMBOS) {
            boolean was = before.contains(c.id());
            boolean is = now.contains(c.id());
            if (is && !was) {
                c.onStart(p);
                p.sendOverlayMessage(Component.translatable("handicap_extras.combo." + c.id()));
            } else if (was && !is) {
                c.onStop(p);
            }
        }
        if (now.isEmpty()) {
            ACTIVE.remove(uuid);
        } else {
            ACTIVE.put(uuid, now);
        }
        for (Combo c : COMBOS) {
            if (now.contains(c.id())) {
                c.onTick(p);
            }
        }
    }

    public static boolean isActive(ServerPlayer p, String comboId) {
        return ACTIVE.getOrDefault(p.getUUID(), Set.of()).contains(comboId);
    }

    public static void forget(UUID player) {
        ACTIVE.remove(player);
    }

    public static void clear() {
        ACTIVE.clear();
    }
}
