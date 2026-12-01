package com.cashgate.chobi.meishe;

import com.cashgate.chobi.model.GetFilterResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Maps API makeup key → item metadata for apply path.
 * Key is usually {@code _id}.
 */
public final class MeisheRemoteMakeupRegistry {

    private static final ConcurrentHashMap<String, GetFilterResponse.FilterItem> BY_KEY =
            new ConcurrentHashMap<>();

    private MeisheRemoteMakeupRegistry() {
    }

    public static void clear() {
        BY_KEY.clear();
    }

    public static boolean isEmpty() {
        return BY_KEY.isEmpty();
    }

    public static int size() {
        return BY_KEY.size();
    }

    public static String keyFor(GetFilterResponse.FilterItem item) {
        if (item == null) return "";
        if (item.get_id() != null && !item.get_id().isEmpty()) return item.get_id();
        if (item.getFolder() != null) return item.getFolder();
        return "";
    }

    public static void register(GetFilterResponse.FilterItem item) {
        String key = keyFor(item);
        if (key == null || key.isEmpty()) {
            return;
        }
        BY_KEY.put(key, item);
    }

    public static GetFilterResponse.FilterItem get(String key) {
        if (key == null) return null;
        return BY_KEY.get(key);
    }

    /** Snapshot for background preload (order undefined). */
    public static List<GetFilterResponse.FilterItem> snapshotItems() {
        return new ArrayList<>(BY_KEY.values());
    }
}

