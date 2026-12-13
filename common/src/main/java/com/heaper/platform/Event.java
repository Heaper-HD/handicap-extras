package com.heaper.platform;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Event<T> {
    private final List<T> listeners = new CopyOnWriteArrayList<>();

    public void register(T listener) {
        listeners.add(listener);
    }

    public List<T> listeners() {
        return listeners;
    }
}
