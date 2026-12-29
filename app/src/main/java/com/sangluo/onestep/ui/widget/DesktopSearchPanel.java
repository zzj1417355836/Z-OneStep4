package com.sangluo.onestep.ui.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.os.Build;
import android.view.WindowInsets;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sangluo.onestep.R;
import com.sangluo.onestep.feature.search.AppSearchIndex;
import com.sangluo.onestep.model.LauncherApp;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** A pane-local overlay. The desktop pager stays attached at its original scroll position. */
public final class DesktopSearchPanel extends LinearLayout {
    private final EditText input;
    private final TextView clear;
    private final TextView empty;
    private final RecyclerView grid;
    private final Results adapter;
    private final Consumer<LauncherApp> launch;
    private final Rect visibleFrame = new Rect();
    private final int[] location = new int[2];
    private final ViewTreeObserver.OnGlobalLayoutListener keyboardListener = this::avoidKeyboard;
    private AppSearchIndex<LauncherApp> index;
    private List<LauncherApp> results = Collections.emptyList();

    public DesktopSearchPanel(Context context, int columns, int iconSize, float textSize,
                              Consumer<LauncherApp> launch, Runnable dismiss) {
        super(context);
        this.launch = launch;
        setOrientation(VERTICAL);
        setClickable(true);
        setBackgroundColor(0xec17201e);
        setPadding(dp(10), dp(12), dp(6), 0);

        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        addView(bar, new LayoutParams(LayoutParams.MATCH_PARENT, dp(48)));
        LinearLayout field = new LinearLayout(context);
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(24));
        pill.setColor(0x25ffffff);
        field.setBackground(pill);
        bar.addView(field, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        input = new EditText(context);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setPadding(dp(16), 0, 0, 0);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(0xbfffffff);
        input.setTextSize(16);
        input.setHint(R.string.desktop_search_hint);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.addView(input, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        clear = action(field, "×", () -> input.setText(""));
        clear.setContentDescription(context.getString(R.string.desktop_search_clear));
        clear.setTextSize(23);
        action(bar, context.getString(android.R.string.cancel), dismiss);

        FrameLayout body = new FrameLayout(context);
        addView(body, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        grid = new RecyclerView(context);
        grid.setLayoutManager(new GridLayoutManager(context, columns));
        adapter = new Results(iconSize, textSize);
        grid.setAdapter(adapter);
        grid.setItemAnimator(null);
        body.addView(grid);
        empty = new TextView(context);
        empty.setGravity(Gravity.CENTER);
        empty.setTextColor(0xddffffff);
        empty.setText(R.string.desktop_search_empty);
        body.addView(empty);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) { filter(); }
        });
        input.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH && (event == null
                    || event.getKeyCode() != KeyEvent.KEYCODE_ENTER)) {
                return false;
            }
            if ((event == null || event.getAction() == KeyEvent.ACTION_DOWN)
                    && !input.getText().toString().trim().isEmpty() && !results.isEmpty()) {
                launch.accept(results.get(0));
            }
            return true;
        });
    }

    private TextView action(LinearLayout parent, String text, Runnable click) {
        TextView button = new TextView(getContext());
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setGravity(Gravity.CENTER);
        button.setMinWidth(dp(48));
        button.setOnClickListener(v -> click.run());
        parent.addView(button, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT));
        return button;
    }

    public void setIndex(AppSearchIndex<LauncherApp> index) {
        this.index = index;
        filter();
    }

    private void filter() {
        String query = input.getText().toString();
        clear.setVisibility(query.isEmpty() ? GONE : VISIBLE);
        List<LauncherApp> updated = index.search(query);
        if (results.equals(updated) && !updated.isEmpty()) {
            return;
        }
        results = updated;
        empty.setVisibility(results.isEmpty() ? VISIBLE : GONE);
        adapter.notifyDataSetChanged();
        grid.scrollToPosition(0);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnGlobalLayoutListener(keyboardListener);
        setAlpha(0);
        setTranslationY(-dp(14));
        animate().alpha(1).translationY(0).setDuration(200).withEndAction(this::avoidKeyboard);
        input.requestFocus();
        input.post(() -> {
            if (input.isAttachedToWindow() && input.hasFocus()) {
                getContext().getSystemService(InputMethodManager.class)
                        .showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    // The keyboard occupies screen pixels, while OneStep can scale the entire main pane.
    private void avoidKeyboard() {
        getWindowVisibleDisplayFrame(visibleFrame);
        getLocationOnScreen(location);
        float scale = 1;
        for (View v = this; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            scale *= v.getScaleY();
        }
        if (scale <= 0 || visibleFrame.isEmpty()) {
            return;
        }
        int bottom = visibleFrame.bottom;
        WindowInsets insets = getRootWindowInsets();
        if (Build.VERSION.SDK_INT >= 30 && insets != null) {
            int ime = insets.getInsets(WindowInsets.Type.ime()).bottom;
            if (ime > 0) {
                int[] root = new int[2];
                getRootView().getLocationOnScreen(root);
                bottom = Math.min(bottom, root[1] + getRootView().getHeight() - ime);
            }
        }
        int overlap = Math.max(0, getHeight() - Math.round((bottom - location[1]) / scale));
        setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), overlap);
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        post(this::avoidKeyboard);
        return super.onApplyWindowInsets(insets);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnGlobalLayoutListener(keyboardListener);
        animate().cancel();
        getContext().getSystemService(InputMethodManager.class)
                .hideSoftInputFromWindow(input.getWindowToken(), 0);
        super.onDetachedFromWindow();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private final class Results extends RecyclerView.Adapter<ResultHolder> {
        private final int iconSize;
        private final float textSize;

        Results(int iconSize, float textSize) {
            this.iconSize = iconSize;
            this.textSize = textSize;
        }

        @Override public ResultHolder onCreateViewHolder(ViewGroup parent, int type) {
            AppShortcutView icon = new AppShortcutView(getContext(), true, iconSize, textSize);
            icon.setLayoutParams(new RecyclerView.LayoutParams(
                    LayoutParams.MATCH_PARENT, dp(iconSize + 54)));
            ResultHolder holder = new ResultHolder(icon);
            icon.setOnClickListener(v -> {
                int position = holder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    launch.accept(results.get(position));
                }
            });
            return holder;
        }

        @Override public void onBindViewHolder(ResultHolder holder, int position) {
            ((AppShortcutView) holder.itemView).bind(results.get(position));
        }

        @Override public int getItemCount() {
            return results.size();
        }
    }

    private static final class ResultHolder extends RecyclerView.ViewHolder {
        ResultHolder(View view) {
            super(view);
        }
    }
}
