package io.github.beykusy.folioseek;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FindNarrationTest {
    private final FindNarration<String> narration = new FindNarration<>();
    private final List<String> spoken = new ArrayList<>();

    private void tick(int count) {
        for (int i = 0; i < count; i++) narration.tick(spoken::add);
    }

    @Test void rapidEditsOnlyAnnounceSettledResult() {
        narration.update("no match");
        tick(FindNarration.QUIET_TICKS - 1);
        narration.update("page 8");
        tick(FindNarration.QUIET_TICKS - 1);
        assertEquals(List.of(), spoken);
        tick(1);
        assertEquals(List.of("page 8"), spoken);
    }

    @Test void changedResultOrNoMatchAnnouncesButDuplicatesDoNot() {
        narration.update("page 8");
        tick(FindNarration.QUIET_TICKS);
        narration.update(new String("page 8"));
        tick(FindNarration.QUIET_TICKS);
        narration.update("page 10");
        tick(FindNarration.QUIET_TICKS);
        narration.update("no match");
        tick(FindNarration.QUIET_TICKS * 3);
        assertEquals(List.of("page 8", "page 10", "no match"), spoken);
    }

    @Test void closingOrClearingCancelsPendingResultAndAllowsANewSession() {
        narration.update("page 8");
        tick(FindNarration.QUIET_TICKS);
        narration.update("page 10");
        narration.clear();
        tick(FindNarration.QUIET_TICKS * 3);
        assertEquals(List.of("page 8"), spoken);
        narration.update("page 8");
        tick(FindNarration.QUIET_TICKS);
        assertEquals(List.of("page 8", "page 8"), spoken);
    }
}
