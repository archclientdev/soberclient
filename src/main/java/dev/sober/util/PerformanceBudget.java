/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.util;

import dev.sober.util.TickWorkBudget;

public final class PerformanceBudget {
    private static final TickWorkBudget WORK = new TickWorkBudget(System::nanoTime);
    private static long lastTick;

    private PerformanceBudget() {
    }

    public static void beginTick() {
        lastTick = WORK.usedNanos();
        WORK.reset(2000000L);
    }

    public static long acquire(long requestedNanos) {
        return false ? WORK.acquire(requestedNanos) : System.nanoTime() + Math.max(0L, requestedNanos);
    }

    public static void record(long startedAt) {
        WORK.record(startedAt);
    }

    public static long lastTickNanos() {
        return lastTick;
    }
}

