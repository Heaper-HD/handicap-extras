package com.heaper.data;

import com.heaper.HandicapExtras;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.*;

public final class ExtraData extends SavedData {
    private static final Codec<ExtraData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.STRING.listOf())
                    .fieldOf("given_limbs").forGetter(d -> d.givenLimbs),
            Codec.unboundedMap(Codec.STRING, Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.FLOAT))
                    .fieldOf("drift").forGetter(d -> d.drift),
            Codec.BOOL.optionalFieldOf("multiplayer_enabled").forGetter(d -> Optional.ofNullable(d.multiplayerEnabled)),
            Codec.BOOL.optionalFieldOf("multiplayer_auto", true).forGetter(d -> d.multiplayerAuto)
    ).apply(i, ExtraData::new));

    public static final SavedDataType<ExtraData> TYPE =
            new SavedDataType<>(HandicapExtras.id("extra_data"), ExtraData::new, CODEC, null);

    private final Map<UUID, List<String>> givenLimbs;
    private final Map<String, Map<UUID, Float>> drift;
    private Boolean multiplayerEnabled;
    private Boolean multiplayerAuto;

    public ExtraData() {
        this(Map.of(), Map.of(), Optional.empty(), true);
    }

    private ExtraData(Map<UUID, List<String>> givenLimbs, Map<String, Map<UUID, Float>> drift, Optional<Boolean> multiplayerEnabled, boolean multiplayerAuto) {
        this.givenLimbs = new HashMap<>();
        givenLimbs.forEach((id, list) -> this.givenLimbs.put(id, new ArrayList<>(list)));
        this.drift = new HashMap<>();
        drift.forEach((key, map) -> this.drift.put(key, new HashMap<>(map)));
        this.multiplayerEnabled = multiplayerEnabled.orElse(null);
        this.multiplayerAuto = multiplayerAuto;
    }

    public static ExtraData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public List<String> givenLimbs(UUID player) {
        return givenLimbs.getOrDefault(player, List.of());
    }

    public void addGivenLimb(UUID player, String handicapId) {
        givenLimbs.computeIfAbsent(player, k -> new ArrayList<>()).add(handicapId);
        setDirty();
    }

    public void clearGivenLimbs(UUID player) {
        if (givenLimbs.remove(player) != null) {
            setDirty();
        }
    }

    public float drift(String key, UUID player) {
        return drift.getOrDefault(key, Map.of()).getOrDefault(player, 0f);
    }

    public void setDrift(String key, UUID player, float value) {
        drift.computeIfAbsent(key, k -> new HashMap<>()).put(player, value);
        setDirty();
    }

    public void clearDrift(String key, UUID player) {
        Map<UUID, Float> map = drift.get(key);
        if (map != null && map.remove(player) != null) {
            setDirty();
        }
    }

    public boolean multiplayerDecided() {
        return multiplayerEnabled != null;
    }

    public boolean multiplayerEnabled() {
        return Boolean.TRUE.equals(multiplayerEnabled);
    }

    public boolean multiplayerAuto() {
        return multiplayerAuto;
    }

    public void setMultiplayer(boolean enabled, boolean auto) {
        multiplayerEnabled = enabled;
        multiplayerAuto = auto;
        setDirty();
    }
}
