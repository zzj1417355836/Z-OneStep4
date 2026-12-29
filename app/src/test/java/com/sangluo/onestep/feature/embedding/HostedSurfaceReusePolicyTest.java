package com.sangluo.onestep.feature.embedding;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HostedSurfaceReusePolicyTest {
    @Test
    public void screenOffAndVisibleKeyguardAreBothLockTransitions() {
        assertTrue(HostedSurfaceReusePolicy.isLockTransition(false, false));
        assertTrue(HostedSurfaceReusePolicy.isLockTransition(false, true));
        assertTrue(HostedSurfaceReusePolicy.isLockTransition(true, true));
    }

    @Test
    public void normalAppSwitchDoesNotRetainSurface() {
        assertFalse(HostedSurfaceReusePolicy.isLockTransition(true, false));
    }

    @Test
    public void relayoutReusesVisibleTaskOrPendingReveal() {
        assertTrue(HostedSurfaceReusePolicy.canResumeSurface(true, true, false, true));
        assertTrue(HostedSurfaceReusePolicy.canResumeSurface(true, true, true, false));
    }

    @Test
    public void freshOrUnresolvedLaunchStillStarts() {
        assertFalse(HostedSurfaceReusePolicy.canResumeSurface(false, true, false, true));
        assertFalse(HostedSurfaceReusePolicy.canResumeSurface(true, false, true, false));
        assertFalse(HostedSurfaceReusePolicy.canResumeSurface(true, true, false, false));
    }

    @Test
    public void pendingImageShareSkipsStaleTaskValidation() {
        assertFalse(HostedSurfaceReusePolicy.shouldValidateReusedTask(true));
        assertTrue(HostedSurfaceReusePolicy.shouldValidateReusedTask(false));
    }

    @Test
    public void matchingVisibleSurfaceStaysVisibleDuringValidation() {
        assertTrue(HostedSurfaceReusePolicy.shouldKeepVisibleDuringValidation(
                true, false, true));
        assertFalse(HostedSurfaceReusePolicy.shouldBeginReveal(
                true, false, false, true));
    }

    @Test
    public void newLaunchAlwaysStartsConcealedReveal() {
        assertTrue(HostedSurfaceReusePolicy.shouldBeginReveal(
                false, false, false, false));
    }

    @Test
    public void resolvedReuseDoesNotRestartReveal() {
        assertFalse(HostedSurfaceReusePolicy.shouldBeginReveal(
                true, true, false, false));
    }

    @Test
    public void pendingRevealIsNotRestartedByRepeatedSync() {
        assertFalse(HostedSurfaceReusePolicy.shouldBeginReveal(
                true, false, true, false));
    }

    @Test
    public void invisibleUnresolvedReuseRestartsReveal() {
        assertTrue(HostedSurfaceReusePolicy.shouldBeginReveal(
                true, false, false, false));
    }
}
