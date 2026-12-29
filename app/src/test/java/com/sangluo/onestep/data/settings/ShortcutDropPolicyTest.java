package com.sangluo.onestep.data.settings;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ShortcutDropPolicyTest {
    private final List<String> original = Arrays.asList("a@0", "b", "c");

    @Test public void replacesOnlyTargetAndPreservesSeparateProfile() {
        assertEquals(Arrays.asList("a@0", "a@999", "c"),
                ShortcutDropPolicy.dock(original, "a@999", 1, 3));
        assertEquals("b", original.get(1));
    }

    @Test public void dockSwapsExistingAppsWithoutDuplicates() {
        assertEquals(Arrays.asList("c", "b", "a@0"),
                ShortcutDropPolicy.dock(original, "a@0", 2, 3));
    }

    @Test public void vacantDockCellsAppendWithoutLeavingGaps() {
        assertEquals(Arrays.asList("a@0", "b", "c", "d"),
                ShortcutDropPolicy.dock(original, "d", 4, 5));
        assertEquals(Arrays.asList("b", "c", "a@0"),
                ShortcutDropPolicy.dock(original, "a@0", 4, 5));
    }

    @Test public void topMovesInBothDirectionsWithoutRemovingOtherApps() {
        assertEquals(Arrays.asList("b", "c", "a@0"),
                ShortcutDropPolicy.top(original, "a@0", 2));
        assertEquals(Arrays.asList("c", "a@0", "b"),
                ShortcutDropPolicy.top(original, "c", 0));
    }

    @Test public void topAddsHiddenAppEvenToEmptyBar() {
        assertEquals(Arrays.asList("a@0", "d", "b", "c"),
                ShortcutDropPolicy.top(original, "d", 1));
        assertEquals(Collections.singletonList("d"),
                ShortcutDropPolicy.top(Collections.emptyList(), "d", 0));
    }

    @Test public void invalidTargetDoesNotAlterOrder() {
        assertEquals(original, ShortcutDropPolicy.dock(original, "d", 3, 3));
        assertEquals(original, ShortcutDropPolicy.top(original, "d", -1));
    }
}
