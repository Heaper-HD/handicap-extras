package com.heaper.behaviour;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class LifecycleTracker<K, V> {
    private final Map<K, Set<V>> lastSeen = new HashMap<>();

    public void update(K key, Set<V> current, Consumer<V> onGive, Consumer<V> onRemove) {
        Set<V> previous = lastSeen.getOrDefault(key, Set.of());
        for (V d : current) {
            if (!previous.contains(d)) {
                onGive.accept(d);
            }
        }
        for (V d : previous) {
            if (!current.contains(d)) {
                onRemove.accept(d);
            }
        }
        if(current.isEmpty()) {
            lastSeen.remove(key);
        } else {
            lastSeen.put(key, new LinkedHashSet<>(current));
        }
    }

    public Set<V> forget(K key) {
        Set<V> removed = lastSeen.remove(key);
        return removed == null ? Set.of() : removed;
    }

    public void clear() {
        lastSeen.clear();
    }
}
