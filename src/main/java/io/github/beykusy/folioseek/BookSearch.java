package io.github.beykusy.folioseek;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class BookSearch {
    private BookSearch() {}

    static List<Integer> findPages(List<String> pages, String query) {
        String needle = fold(query.strip());
        if (needle.isEmpty()) return List.of();
        List<Integer> result = new ArrayList<>();
        for (int page = 0; page < pages.size(); page++) {
            if (fold(pages.get(page)).contains(needle)) result.add(page);
        }
        return List.copyOf(result);
    }

    static int fromPage(List<Integer> matches, int currentPage) {
        if (matches.isEmpty()) return -1;
        for (int index = 0; index < matches.size(); index++) {
            if (matches.get(index) >= currentPage) return index;
        }
        return 0;
    }

    static int step(List<Integer> matches, int selected, int delta) {
        return matches.isEmpty() ? -1 : Math.floorMod(selected + delta, matches.size());
    }

    private static String fold(String value) {
        return Normalizer.normalize(value.toUpperCase(Locale.ROOT).toLowerCase(Locale.ROOT),
            Normalizer.Form.NFC);
    }
}
