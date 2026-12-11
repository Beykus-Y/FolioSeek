package io.github.beykusy.folioseek;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FindLayoutTest {
    @Test void defaultScaledWindowUsesRailAwayFromDone() {
        var layout = FindLayout.fit(427, 240, 216, 196);
        assertTrue(layout.inputX() > 427 / 2 + 100);
        assertTrue(layout.statusX() + layout.statusWidth() <= 427);
    }

    @Test void tallNarrowWindowPutsAllControlsBelowDone() {
        var layout = FindLayout.fit(480, 360, 216, 196);
        assertTrue(layout.inputY() > 216 && layout.buttonsY() > 216);
        assertTrue(layout.statusY() + 20 <= 360);
    }

    @Test void compactViewportKeepsDoneUncovered() {
        var layout = FindLayout.fit(320, 220, 216, 196);
        assertTrue(layout.buttonsY() + 20 < 196);
        assertTrue(layout.statusY() + 20 < 196);
    }
}
