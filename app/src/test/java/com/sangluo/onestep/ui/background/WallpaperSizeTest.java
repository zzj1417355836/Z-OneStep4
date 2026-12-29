package com.sangluo.onestep.ui.background;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WallpaperSizeTest {
    @Test
    public void preservesPhoneScreenshotsWithoutUpscaling() {
        assertEquals(1.0, WallpaperSize.scale(1200, 2608), 0.0);
        assertEquals(1.0, WallpaperSize.scale(320, 240), 0.0);
    }

    @Test
    public void boundsLargePhotosInEitherOrientation() {
        double scale = WallpaperSize.scale(8000, 6000);
        assertEquals(scale, WallpaperSize.scale(6000, 8000), 0.0);
        assertTrue(scale > 0.29 && (int) (8000 * scale) * (int) (6000 * scale) <= 4194304);
    }

    @Test
    public void limitsPanoramasAndAvoidsIntegerOverflow() {
        assertEquals(0.25, WallpaperSize.scale(16384, 128), 0.0);
        assertEquals(2048.0 / 65536, WallpaperSize.scale(65536, 65536), 0.0);
    }
}
