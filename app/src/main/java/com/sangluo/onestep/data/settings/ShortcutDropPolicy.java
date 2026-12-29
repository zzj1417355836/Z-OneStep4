package com.sangluo.onestep.data.settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Resolves a drop using the visible order, not the order of the installed app catalog. */
public final class ShortcutDropPolicy {
    private ShortcutDropPolicy() {}

    public static List<String> dock(List<String> current, String key, int target, int columns) {
        List<String> result = new ArrayList<>(current);
        if (target < 0 || target >= columns) return result;
        int source = result.indexOf(key);
        if (target >= result.size()) {
            result.remove(key);
            result.add(key);
        } else if (source >= 0) {
            Collections.swap(result, source, target);
        } else {
            result.set(target, key);
        }
        return result;
    }

    public static List<String> top(List<String> visible, String key, int target) {
        List<String> result = new ArrayList<>(visible);
        if (target < 0 || target > result.size()) return result;
        result.remove(key);
        result.add(Math.min(target, result.size()), key);
        return result;
    }
}
