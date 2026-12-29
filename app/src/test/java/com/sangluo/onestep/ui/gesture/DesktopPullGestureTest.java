package com.sangluo.onestep.ui.gesture;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DesktopPullGestureTest {
    private final DesktopPullGesture pull = new DesktopPullGesture(8, 60);

    @Test public void clickAndJitterRemainWithShortcut() {
        pull.start(30, 40);
        assertFalse(pull.move(34, 47));
        assertFalse(pull.isCaptured());
    }

    @Test public void pullCancelsShortcutBeforeOpeningExactlyOnce() {
        pull.start(20, 30);
        assertFalse(pull.move(23, 48));
        assertTrue(pull.isCaptured());
        assertFalse(pull.move(24, 89));
        assertTrue(pull.move(24, 90));
        assertFalse(pull.move(24, 180));
    }

    @Test public void pagerAndUpwardGesturesStayLockedOut() {
        pull.start(0, 0);
        assertFalse(pull.move(30, 4));
        assertFalse(pull.move(30, 90));
        assertFalse(pull.isCaptured());
        pull.start(0, 100);
        assertFalse(pull.move(0, 85));
        assertFalse(pull.move(0, 180));
        assertFalse(pull.isCaptured());
    }

    @Test public void diagonalDoesNotTrigger() {
        pull.start(0, 0);
        assertFalse(pull.move(40, 60));
        assertFalse(pull.isCaptured());
    }

    @Test public void secondFingerOrCornerCancellationStopsSearchUntilNextDown() {
        pull.start(0, 0);
        pull.move(0, 20);
        pull.cancel();
        assertFalse(pull.move(0, 100));
        pull.start(0, 0);
        assertTrue(pull.move(0, 65));
    }
}
