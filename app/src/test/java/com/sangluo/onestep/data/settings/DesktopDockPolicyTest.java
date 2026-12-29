package com.sangluo.onestep.data.settings;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DesktopDockPolicyTest {
    private final List<String> apps = Arrays.asList("a@0", "b", "c", "a@999", "d");

    @Test public void unconfiguredKeepsExistingLastRow() {
        assertEquals(Arrays.asList("c", "a@999", "d"), DesktopDockPolicy.resolve(apps, null, 3));
    }

    @Test public void emptySelectionHidesDock() {
        assertTrue(DesktopDockPolicy.resolve(apps, Collections.emptyList(), 3).isEmpty());
    }

    @Test public void preservesOrderAndProfilesWhileDroppingMissingAndDuplicateKeys() {
        assertEquals(Arrays.asList("a@999", "a@0", "c"), DesktopDockPolicy.resolve(apps,
                Arrays.asList("missing", "a@999", "a@0", "a@999", "c"), 3));
    }

    @Test public void narrowerGridDoesNotEraseSavedItems() {
        List<String> saved = Arrays.asList("d", "c", "b", "a@0");
        assertEquals(saved.subList(0, 3), DesktopDockPolicy.resolve(apps, saved, 3));
        assertEquals(saved, DesktopDockPolicy.resolve(apps, saved, 4));
    }

    @Test public void installingAppsDoesNotReplacePinnedOnes() {
        assertEquals(Collections.singletonList("b"),
                DesktopDockPolicy.resolve(apps, Collections.singletonList("b"), 5));
    }
}
