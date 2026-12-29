package com.sangluo.onestep.ui.gesture;

import android.content.ClipData;
import android.graphics.drawable.ColorDrawable;
import android.view.DragEvent;
import android.view.View;
import android.widget.LinearLayout;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/** Only accepts shortcuts dragged within this window. No global drag or URI grants. */
public final class ShortcutDrag {
    private final String key;

    private ShortcutDrag(String key) {
        this.key = key;
    }

    public static void source(View icon, String key) {
        icon.setOnLongClickListener(view -> view.startDragAndDrop(
                ClipData.newPlainText("shortcut", ""), new View.DragShadowBuilder(view),
                new ShortcutDrag(key), 0));
    }

    public static void target(View surface, LinearLayout row, BooleanSupplier enabled,
                              BiConsumer<String, Integer> drop) {
        surface.setOnDragListener(new View.OnDragListener() {
            final ColorDrawable highlight = new ColorDrawable(0x664cbd91);
            int position = -1;

            @Override public boolean onDrag(View view, DragEvent event) {
                if (!(event.getLocalState() instanceof ShortcutDrag)) return false;
                switch (event.getAction()) {
                    case DragEvent.ACTION_DRAG_STARTED:
                        return enabled.getAsBoolean();
                    case DragEvent.ACTION_DRAG_LOCATION:
                    case DragEvent.ACTION_DROP:
                        // Drag coordinates are local to the receiving view (including viewport scale).
                        float x = event.getX() + view.getScrollX() - row.getLeft();
                        int next = 0;
                        while (next < row.getChildCount() && x >= row.getChildAt(next).getRight()) {
                            next++;
                        }
                        if (row == view && next == row.getChildCount()) next--;
                        if (next != position) {
                            row.getOverlay().remove(highlight);
                            position = next;
                            View cell = row.getChildAt(next);
                            if (cell != null) {
                                highlight.setBounds(cell.getLeft(), 0, cell.getRight(), row.getHeight());
                                row.getOverlay().add(highlight);
                            }
                        }
                        if (event.getAction() == DragEvent.ACTION_DROP) {
                            if (next < 0 || !enabled.getAsBoolean()) return false;
                            String key = ((ShortcutDrag) event.getLocalState()).key;
                            int index = next;
                            // Don't detach the drag targets during dispatch of ACTION_DROP.
                            view.post(() -> {
                                if (view.isAttachedToWindow() && enabled.getAsBoolean()) {
                                    drop.accept(key, index);
                                }
                            });
                        }
                        return true;
                    case DragEvent.ACTION_DRAG_EXITED:
                    case DragEvent.ACTION_DRAG_ENDED:
                        row.getOverlay().remove(highlight);
                        position = -1;
                        return true;
                    default:
                        return true;
                }
            }
        });
    }
}
