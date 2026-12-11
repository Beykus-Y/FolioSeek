package io.github.beykusy.folioseek;

/** Coordinates relative to the vanilla reader, not physical monitor pixels. */
record FindLayout(int inputX, int inputY, int inputWidth, int buttonsX, int buttonsY,
                  int statusX, int statusY, int statusWidth) {
    private static final int BUTTONS_WIDTH = 64;
    private static final int GAP = 4;
    private static final int ROW_HEIGHT = 20;
    private static final int STATUS_HEIGHT = 20; // Room for two wrapped nine-pixel lines.

    static FindLayout fit(int width, int height, int nativeBottom, int nativeFooterTop) {
        int sideX = width / 2 + 104;
        int availableSide = width - sideX - GAP;
        int rowWidth = Math.max(100, Math.min(208, width - GAP * 2));
        int bottomY = nativeBottom + GAP;
        if (bottomY + ROW_HEIGHT + 2 + STATUS_HEIGHT <= height - 2) {
            return inline(width, rowWidth, bottomY);
        }
        // A 427×240 effective viewport (854×480 at 2×) has no space below Done,
        // but a right-hand rail still leaves the entire book and footer visible.
        if (availableSide >= 92) {
            int sideWidth = Math.min(144, availableSide);
            return new FindLayout(sideX, 8, sideWidth, sideX, 31, sideX, 54, sideWidth);
        }
        // At tiny widths, float above Done instead of covering it. The Find preview
        // already pauses standard book controls; never move shared lectern controls.
        int maxY = Math.min(height - 43, nativeFooterTop - 43);
        return inline(width, rowWidth, Math.max(2, maxY));
    }

    private static FindLayout inline(int width, int rowWidth, int y) {
        int x = Math.max(2, (width - rowWidth) / 2);
        int searchWidth = rowWidth - BUTTONS_WIDTH - GAP;
        return new FindLayout(x, y, searchWidth, x + searchWidth + GAP, y, x, y + 22, rowWidth);
    }
}
