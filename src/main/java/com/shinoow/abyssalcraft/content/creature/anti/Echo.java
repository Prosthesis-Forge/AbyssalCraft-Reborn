package com.shinoow.abyssalcraft.content.creature.anti;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

/** Takes something in each tick and gives it back a second later. */
final class Echo<T> {

    private static final int DELAY = 20;

    private final Deque<T> past = new ArrayDeque<>();

    /** Returns what it took in a second ago, or null if that was nothing. */
    @Nullable
    T pass(T now) {
        past.addLast(now);
        return past.size() > DELAY ? past.removeFirst() : null;
    }

    void forget() {
        past.clear();
    }
}
