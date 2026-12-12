package io.github.beykusy.folioseek;

import java.util.Objects;
import java.util.function.Consumer;

/** Coalesces rapid edits and navigation into one announcement after half a second at 20 ticks/s. */
final class FindNarration<T> {
    static final int QUIET_TICKS = 10;
    private T pending;
    private T delivered;
    private int ticksRemaining;

    void update(T result) {
        pending = result;
        ticksRemaining = QUIET_TICKS;
    }

    void tick(Consumer<T> speak) {
        if (ticksRemaining == 0 || --ticksRemaining != 0 || Objects.equals(pending, delivered)) return;
        delivered = pending;
        speak.accept(delivered);
    }

    void clear() {
        pending = null;
        delivered = null;
        ticksRemaining = 0;
    }
}
