package io.github.beykusy.folioseek;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FindLayoutTest {
    // Packaged-client captures of the vanilla single-page book at 1× and 2× both
    // place its right edge 69 pixels right of the screen centre (bottom at 181),
    // with Done at y=196..216. The constants below use those measured bounds.
    private static final int BOOK_RIGHT_OF_CENTRE = 69;
    private static final int BOOK_BOTTOM = 181;
    private static final int BUTTONS_WIDTH = 64;

    @Test void defaultScaledWindowUsesRailAwayFromDone() {
        var layout = FindLayout.fit(427, 240, 216, 196);
        assertTrue(layout.inputX() > 427 / 2 + 100);
        assertTrue(layout.statusX() + layout.statusWidth() <= 427);
        assertClearOfBookAndDone(layout, 427, 240, 196);
    }

    @Test void tallNarrowWindowPutsAllControlsBelowDone() {
        var layout = FindLayout.fit(480, 360, 216, 196);
        assertTrue(layout.inputY() > 216 && layout.buttonsY() > 216);
        assertTrue(layout.statusY() + 20 <= 360);
        assertClearOfBookAndDone(layout, 480, 360, 196);
    }

    @Test void compactViewportKeepsDoneUncovered() {
        var layout = FindLayout.fit(320, 220, 216, 196);
        assertTrue(layout.buttonsY() + 20 < 196);
        assertTrue(layout.statusY() + 20 < 196);
        assertClearOfBookAndDone(layout, 320, 220, 196);
    }

    @Test void smallestAutoViewportUsesCompactRailClearOfBookAndDone() {
        // 320×240 effective is the smallest Auto GUI size (e.g. 640×480 at 2× or
        // 960×720 at 3×). There is no room below Done for a row plus status, and
        // the old layout floated the panel over the lower book at y=153.
        var layout = FindLayout.fit(320, 240, 216, 196);
        assertEquals(236, layout.inputX());
        assertEquals(80, layout.inputWidth());
        assertEquals(236, layout.buttonsX());
        assertEquals(31, layout.buttonsY());
        assertEquals(80, layout.statusWidth());
        assertTrue(layout.statusLines() >= 3,
            "Narrow rail must leave room for the wrapped result/hint text");
        assertClearOfBookAndDone(layout, 320, 240, 196);
    }

    @Test void compactRailFitsExactlyTheButtonRowAtItsLowerBound() {
        var layout = FindLayout.fit(288, 240, 216, 196);
        assertEquals(64, layout.inputWidth());
        assertTrue(layout.buttonsX() + BUTTONS_WIDTH <= 288);
        assertClearOfBookAndDone(layout, 288, 240, 196);
    }

    @Test void tallSmallWidthStillPrefersBelowDoneOverRail() {
        var layout = FindLayout.fit(320, 300, 216, 196);
        assertTrue(layout.inputY() > 216 && layout.buttonsY() > 216);
        assertEquals(2, layout.statusLines());
        assertClearOfBookAndDone(layout, 320, 300, 196);
    }

    private static void assertClearOfBookAndDone(FindLayout layout, int width, int height, int footerTop) {
        int statusBottom = layout.statusY() + layout.statusLines() * 9 + 2;
        int statusHeight = statusBottom - layout.statusY();
        // Every control fits inside the effective viewport.
        assertTrue(layout.inputX() >= 0 && layout.inputY() >= 0
            && layout.inputX() + layout.inputWidth() <= width
            && layout.inputY() + 20 <= height);
        assertTrue(layout.buttonsX() >= 0 && layout.buttonsY() >= 0
            && layout.buttonsX() + BUTTONS_WIDTH <= width
            && layout.buttonsY() + 20 <= height);
        assertTrue(layout.statusX() >= 0 && layout.statusY() >= 0
            && layout.statusX() + layout.statusWidth() <= width
            && statusBottom <= height);
        // No control (including the wrapped status background) overlaps the
        // measured book rectangle (centre-74 .. centre+69, up to y=181; top
        // taken from 0 so the check stays conservative) or Done (200 wide).
        int bookLeft = width / 2 - 74;
        int doneLeft = width / 2 - 100;
        int[][] controls = {
            {layout.inputX(), layout.inputY(), layout.inputWidth(), 20},
            {layout.buttonsX(), layout.buttonsY(), BUTTONS_WIDTH, 20},
            {layout.statusX(), layout.statusY(), layout.statusWidth(), statusHeight},
        };
        for (int[] control : controls) {
            assertTrue(!overlaps(control, bookLeft, 0, BOOK_RIGHT_OF_CENTRE + 74, BOOK_BOTTOM),
                "Find controls must not cover the book");
            assertTrue(!overlaps(control, doneLeft, footerTop, 200, 20),
                "Find controls must not cover Done");
        }
    }

    private static boolean overlaps(int[] rect, int x, int y, int width, int height) {
        return rect[0] < x + width && x < rect[0] + rect[2]
            && rect[1] < y + height && y < rect[1] + rect[3];
    }
}
