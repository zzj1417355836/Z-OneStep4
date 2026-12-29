package com.sangluo.onestep.ui.background;

import android.annotation.SuppressLint;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.widget.ImageView;

import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** One selection per instance. The desktop, preview and blur share immutable pixels. */
public final class DesktopWallpaper {
    private final Uri uri;
    private final Set<ImageView> pendingViews = Collections.newSetFromMap(new WeakHashMap<>());
    private volatile Drawable.ConstantState pixels;

    public DesktopWallpaper(Uri uri) {
        this.uri = uri;
    }

    // Main thread only. Each view gets its own drawable bounds and callback.
    public void bind(ImageView view) {
        Drawable.ConstantState state = pixels;
        if (state == null) {
            pendingViews.add(view);
        } else {
            view.setImageDrawable(state.newDrawable(view.getResources()));
        }
    }

    public void bindPendingViews() {
        for (ImageView view : pendingViews) {
            view.setImageDrawable(pixels.newDrawable(view.getResources()));
        }
        pendingViews.clear();
    }

    public Drawable drawable(Context context) {
        Drawable.ConstantState state = pixels;
        return state == null ? null : state.newDrawable(context.getResources());
    }

    // Queued once, before the blur job on the same single-thread executor.
    @SuppressLint("MissingPermission")
    public void load(Context context, Drawable fallback) {
        Drawable chosen = uri == null ? null : decode(context);
        if (chosen == null) {
            try {
                chosen = WallpaperManager.getInstance(context).getDrawable();
            } catch (RuntimeException | OutOfMemoryError e) {
                Log.w("OneStep40", "System wallpaper unavailable: " + e.getClass().getSimpleName());
            }
        }
        Drawable.ConstantState state = chosen == null ? null : chosen.getConstantState();
        pixels = state == null ? fallback.getConstantState() : state;
    }

    private Drawable decode(Context context) {
        try {
            Bitmap bitmap = ImageDecoder.decodeBitmap(
                    ImageDecoder.createSource(context.getContentResolver(), uri),
                    (decoder, info, source) -> {
                        // The blur renderer uses a software Canvas.
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        int width = info.getSize().getWidth();
                        int height = info.getSize().getHeight();
                        double scale = WallpaperSize.scale(width, height);
                        if (scale < 1.0) {
                            decoder.setTargetSize(Math.max(1, (int) (width * scale)),
                                    Math.max(1, (int) (height * scale)));
                        }
                    });
            return new BitmapDrawable(context.getResources(), bitmap);
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            Log.w("OneStep40", "Wallpaper decode failed: " + e.getClass().getSimpleName());
        }
        return null;
    }
}
