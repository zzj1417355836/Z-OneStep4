package com.sangluo.onestep.feature.embedding;

/** Keeps a proven hosted surface visible while its task identity is revalidated. */
public final class HostedSurfaceReusePolicy {
    private HostedSurfaceReusePolicy() {
    }

    public static boolean isLockTransition(boolean interactive, boolean keyguardLocked) {
        return !interactive || keyguardLocked;
    }

    public static boolean shouldKeepVisibleDuringValidation(
            boolean matchingLaunchRequest, boolean revealPending, boolean surfaceVisible) {
        return matchingLaunchRequest && !revealPending && surfaceVisible;
    }

    public static boolean shouldBeginReveal(
            boolean reusingHostedApp, boolean taskResolved, boolean revealPending,
            boolean keepingVisibleDuringValidation) {
        if (!reusingHostedApp) {
            return true;
        }
        return !taskResolved && !revealPending && !keepingVisibleDuringValidation;
    }

    /** Only a proven visible task or its pending reveal can skip a duplicate start. */
    public static boolean canResumeSurface(boolean existingDisplayWithoutPendingLaunch,
                                           boolean resolved, boolean revealPending,
                                           boolean visible) {
        return existingDisplayWithoutPendingLaunch && resolved && (visible || revealPending);
    }

    public static boolean shouldValidateReusedTask(boolean imageShareLaunchGuardActive) {
        return !imageShareLaunchGuardActive;
    }
}
