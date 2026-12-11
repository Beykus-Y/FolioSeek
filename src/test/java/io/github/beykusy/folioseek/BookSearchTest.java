package io.github.beykusy.folioseek;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BookSearchTest {
    @Test void listsEachMatchingPageOnceInOrder() {
        assertEquals(List.of(0, 2), BookSearch.findPages(List.of("a a", "none", "A"), "a"));
    }

    @Test void foldsCyrillicAndCanonicalUnicode() {
        assertEquals(List.of(0, 1, 2), BookSearch.findPages(List.of("СНЕГ", "снегирь", "снег "), " СНЕГ "));
        assertEquals(List.of(0), BookSearch.findPages(List.of("Cafe\u0301", "Cafe"), "CAFÉ"));
    }

    @Test void supportsSupplementaryCharactersAndCaseExpansion() {
        assertEquals(List.of(0), BookSearch.findPages(List.of("😀 Straße", "😀 Weg"), "STRASSE"));
        assertEquals(List.of(0, 1), BookSearch.findPages(List.of("😀 Straße", "😀 Weg"), "😀"));
    }

    @Test void emptyQueriesAndBooksReturnNoMatches() {
        assertEquals(List.of(), BookSearch.findPages(List.of("sample"), "  "));
        assertEquals(List.of(), BookSearch.findPages(List.of(), "sample"));
        assertEquals(-1, BookSearch.step(List.of(), -1, 1));
    }

    @Test void choosesCurrentOrFollowingPageAndWraps() {
        var matches = List.of(1, 3, 5);
        assertEquals(1, BookSearch.fromPage(matches, 3));
        assertEquals(2, BookSearch.fromPage(matches, 4));
        assertEquals(0, BookSearch.fromPage(matches, 20));
        assertEquals(2, BookSearch.step(matches, 0, -1));
        assertEquals(0, BookSearch.step(matches, 2, 1));
    }

    @Test void replacementBookDoesNotInheritMatches() {
        assertEquals(List.of(0), BookSearch.findPages(List.of("target"), "target"));
        assertEquals(List.of(), BookSearch.findPages(List.of("new book"), "target"));
    }
}
