package com.sangluo.onestep.data.settings;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Partitions the launcher catalog without changing the search or top strip order. */
public final class DesktopDockPolicy {
    private DesktopDockPolicy() {}

    public static List<String> resolve(List<String> catalog, List<String> saved, int columns) {
        // A missing preference preserves the legacy last row. An empty list hides the dock.
        if (saved == null) {
            return new ArrayList<>(catalog.subList(Math.max(0, catalog.size() - columns),
                    catalog.size()));
        }
        Set<String> available = new LinkedHashSet<>(catalog);
        List<String> dock = new ArrayList<>();
        for (String key : saved) {
            if (dock.size() == columns) {
                break;
            }
            if (available.remove(key)) {
                dock.add(key);
            }
        }
        return dock;
    }
}
