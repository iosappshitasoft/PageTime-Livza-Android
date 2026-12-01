package com.cashgate.chobi.meishe;

import com.cashgate.chobi.model.GetFilterResponse;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Maps API filter key → item metadata for apply path.
 */
public final class MeisheRemoteFilterRegistry {

    private static final ConcurrentHashMap<String, GetFilterResponse.FilterItem> BY_KEY =
            new ConcurrentHashMap<>();

    private MeisheRemoteFilterRegistry() {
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
        if (item == null) {
            return "";
        }
        // Prefer stable id; fallback to folder (older API).
        if (item.get_id() != null && !item.get_id().isEmpty()) {
            return item.get_id();
        }
        return item.getFolder() != null ? item.getFolder() : "";
    }

    public static void register(GetFilterResponse.FilterItem item) {
        String key = keyFor(item);
        if (key == null || key.isEmpty()) {
            return;
        }
        BY_KEY.put(key, item);
    }

    public static GetFilterResponse.FilterItem get(String key) {
        if (key == null) {
            return null;
        }
        return BY_KEY.get(key);
    }
}
