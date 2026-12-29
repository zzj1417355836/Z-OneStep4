package com.sangluo.onestep.ui.background;

/** Bounds decoded wallpaper memory while keeping the aspect ratio for center cropping. */
final class WallpaperSize {
    private static final int MAX_EDGE = 4096;
    private static final int MAX_PIXELS = 4 * 1024 * 1024;

    static double scale(int width, int height) {
        double byArea = Math.sqrt(MAX_PIXELS / ((double) width * height));
        double byEdge = (double) MAX_EDGE / Math.max(width, height);
        return Math.min(1.0, Math.min(byArea, byEdge));
    }

    private WallpaperSize() {}
}
