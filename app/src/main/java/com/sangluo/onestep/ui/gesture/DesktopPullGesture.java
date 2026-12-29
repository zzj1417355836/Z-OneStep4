package com.sangluo.onestep.ui.gesture;

/** Lock direction once so a horizontal page turn cannot become a search halfway through. */
public final class DesktopPullGesture {
    private final int slop;
    private final int threshold;
    private float startX;
    private float startY;
    private boolean tracking;
    private boolean captured;

    public DesktopPullGesture(int slop, int threshold) {
        this.slop = slop;
        this.threshold = threshold;
    }

    public void start(float x, float y) {
        startX = x;
        startY = y;
        tracking = true;
        captured = false;
    }

    public boolean move(float x, float y) {
        if (!tracking) {
            return false;
        }
        float dx = Math.abs(x - startX);
        float dy = y - startY;
        if (!captured && Math.max(dx, Math.abs(dy)) > slop) {
            if (dy <= dx * 1.5f) {
                tracking = false;
                return false;
            }
            captured = true;
        }
        if (captured && dy >= threshold && dy > dx * 1.5f) {
            tracking = false;
            return true;
        }
        return false;
    }

    public void cancel() {
        tracking = false;
    }

    public boolean isCaptured() {
        return captured;
    }
}
