package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

/** Eagerly initialised, thread-safe Singleton. */
public final class IdGenerator {
    private static final IdGenerator INSTANCE = new IdGenerator();
    private final AtomicInteger counter = new AtomicInteger();

    private IdGenerator() { }

    public static IdGenerator getInstance() { return INSTANCE; }

    public int next() { return counter.incrementAndGet(); }

    /** Keeps new ids above ids loaded from disk. */
    public void ensureAtLeast(int id) { counter.accumulateAndGet(id, Math::max); }
}
