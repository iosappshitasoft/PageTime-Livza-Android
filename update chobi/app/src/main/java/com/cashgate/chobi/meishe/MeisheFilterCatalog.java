package com.cashgate.chobi.meishe;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lists packaged filters from assets (see {@code assets/meishefilters_manifest.json})
 * and reads display names from each folder's {@code info.json}.
 * <p>
 * Folder naming: use underscores only (e.g. {@code meishefilter_heart}), not dots,
 * so {@link android.content.res.AssetManager#list(String)} works if you extend discovery later.
 */
public final class MeisheFilterCatalog {

    private static final String TAG = "MeisheFilterCatalog";
    private static final String MANIFEST = "meishefilters_manifest.json";
    private static final Object ROOT_ASSET_INDEX_LOCK = new Object();
    private static volatile Map<String, String> rootAssetNameIndex;

    private MeisheFilterCatalog() {}

    public static final class SheetRow {
        public final String label;
        /** {@code null} = None; packaged = asset folder e.g. meishefilter_heart; else builtin fx name */
        public final String value;
        public final boolean packaged;
        /**
         * Path under assets for cover image (from {@code info.json} {@code cover}), e.g. {@code meishefilter_heart/uuid.webp}.
         */
        @Nullable public final String coverAssetPath;
        /**
         * Path under assets for optional Lottie preview; first match among
         * {@code sheet_preview.json}, {@code preview.json}, {@code lottie.json} in the filter folder.
         */
        @Nullable public final String lottieAssetPath;
        /**
         * Optional HTTPS URL for thumbnail (API {@code image_path}); takes precedence over asset cover in UI.
         */
        @Nullable public final String remoteCoverUrl;

        public SheetRow(String label, String value, boolean packaged,
                        @Nullable String coverAssetPath, @Nullable String lottieAssetPath,
                        @Nullable String remoteCoverUrl) {
            this.label = label;
            this.value = value;
            this.packaged = packaged;
            this.coverAssetPath = coverAssetPath;
            this.lottieAssetPath = lottieAssetPath;
            this.remoteCoverUrl = remoteCoverUrl;
        }
    }

    public static List<SheetRow> buildSheetRows(Context context) {
        List<SheetRow> rows = new ArrayList<>();
        rows.add(new SheetRow("None", null, false, null, null, null));

        for (ManifestEntry e : readManifestEntries(context)) {
            String resolved = resolveCanonicalAssetFolder(context, e.folder);
            String label = (e.label != null && !e.label.isEmpty())
                    ? e.label
                    : readPackageDisplayName(context, resolved);
            String coverPath = null;
            String lottiePath = null;
            try {
                PackageInfo info = readPackageInfoFromAssets(context, resolved);
                if (info.coverFileName != null && !info.coverFileName.isEmpty()) {
                    String p = resolved + "/" + info.coverFileName;
                    if (assetExists(context, p)) coverPath = p;
                }
                lottiePath = firstExistingAssetPath(context, resolved,
                        new String[]{"sheet_preview.json", "preview.json", "lottie.json"});
            } catch (Exception ex) {
                Log.w(TAG, "preview paths for " + resolved + ": " + ex.getMessage());
            }
            rows.add(new SheetRow(label, resolved, true, coverPath, lottiePath, null));
        }

        // Built-in capture filters (same as before)
      /*  rows.add(new SheetRow("Film-like", "Mace", false, null, null));
        rows.add(new SheetRow("Night", "Lace", false, null, null));
        rows.add(new SheetRow("Autumn", "Sage", false, null, null));
        rows.add(new SheetRow("Brighten", "Mall", false, null, null));
        rows.add(new SheetRow("Sunset", "Sara", false, null, null));
        rows.add(new SheetRow("Cool", "Sap", false, null, null));
        rows.add(new SheetRow("Cozily", "Maid", false, null, null));
        rows.add(new SheetRow("Creamy", "Pinky", false, null, null));
        rows.add(new SheetRow("Fresh", "Fresh", false, null, null));
        rows.add(new SheetRow("Sweet", "Sweet", false, null, null));*/

        return rows;
    }

    /** Folders under assets/ that contain a Meishe videofx package (each has info.json). */
    public static List<String> getPackagedAssetFolders(Context context) {
        List<String> out = new ArrayList<>();
        for (ManifestEntry e : readManifestEntries(context)) {
            out.add(resolveCanonicalAssetFolder(context, e.folder));
        }
        return out;
    }

    private static final class ManifestEntry {
        final String folder;
        /** Optional display name from manifest (see {@code label} in JSON). */
        final String label;

        ManifestEntry(String folder, String label) {
            this.folder = folder;
            this.label = label;
        }
    }

    private static List<ManifestEntry> readManifestEntries(Context context) {
        try (InputStream in = context.getAssets().open(MANIFEST)) {
            String json = readAll(in);
            JSONArray arr = new JSONArray(json);
            List<ManifestEntry> out = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String folder = o.optString("folder", "");
                if (folder.isEmpty()) continue;
                String label = o.optString("label", "");
                if (label.isEmpty()) label = null;
                out.add(new ManifestEntry(folder, label));
            }
            return out;
        } catch (Exception e) {
            Log.w(TAG, "manifest missing or invalid, default butterfly only: " + e.getMessage());
            return Collections.singletonList(new ManifestEntry("meishefilter_butterfly", null));
        }
    }

    /**
     * Match manifest folder string to the real name under {@code assets/} (Android is case-sensitive).
     * Uses {@link android.content.res.AssetManager#list(String)} on the assets root.
     */
    public static String resolveCanonicalAssetFolder(Context context, String preferred) {
        if (preferred == null || preferred.isEmpty()) return preferred;
        // Fast path: if the preferred folder already exists, avoid expensive assets root listing.
        if (assetExists(context, preferred + "/info.json")) {
            return preferred;
        }
        try {
            String pl = preferred.toLowerCase(Locale.ROOT);
            Map<String, String> index = getRootAssetNameIndex(context);
            String canonical = index.get(pl);
            if (canonical != null) {
                if (!canonical.equals(preferred)) {
                    Log.i(TAG, "Resolved asset folder casing: \"" + preferred + "\" → \"" + canonical + "\"");
                }
                return canonical;
            }
        } catch (Exception e) {
            Log.w(TAG, "resolveCanonicalAssetFolder failed: " + e.getMessage());
        }
        return preferred;
    }

    private static Map<String, String> getRootAssetNameIndex(Context context) throws IOException {
        Map<String, String> cached = rootAssetNameIndex;
        if (cached != null) return cached;
        synchronized (ROOT_ASSET_INDEX_LOCK) {
            cached = rootAssetNameIndex;
            if (cached != null) return cached;
            Map<String, String> built = new HashMap<>();
            String[] roots = context.getAssets().list("");
            if (roots != null) {
                for (String name : roots) {
                    if (name == null || name.isEmpty()) continue;
                    built.put(name.toLowerCase(Locale.ROOT), name);
                }
            }
            rootAssetNameIndex = built;
            return built;
        }
    }

    static String readPackageDisplayName(Context context, String assetFolder) {
        String folder = resolveCanonicalAssetFolder(context, assetFolder);
        try (InputStream in = context.getAssets().open(folder + "/info.json")) {
            String json = readAll(in);
            JSONObject o = new JSONObject(json);
            String name = o.optString("name", "");
            if (!name.isEmpty()) return name;
            return folder;
        } catch (Exception e) {
            Log.w(TAG, "info.json read failed for " + folder + " (from manifest \"" + assetFolder + "\"): " + e.getMessage());
            return folder;
        }
    }

    /** Parse info.json from internal storage (remote-downloaded filter folder). */
    public static PackageInfo readPackageInfoFromInternalDir(String absoluteDir) throws Exception {
        File dir = new File(absoluteDir);
        File infoFile = new File(dir, "info.json");
        try (InputStream in = new FileInputStream(infoFile)) {
            String json = readAll(in);
            JSONObject o = new JSONObject(json);
            PackageInfo p = new PackageInfo();
            p.uuid = o.optString("uuid", "");
            p.packageFileName = o.optString("packageFileName", "");
            p.coverFileName = o.optString("cover", "");
            p.displayName = o.optString("name", dir.getName());
            p.isPostPackage = o.optInt("isPostPackage", 0);
            p.kind = o.optInt("kind", 2);
            if (p.uuid.isEmpty()) {
                throw new IllegalArgumentException("missing uuid in info.json (internal)");
            }
            return p;
        }
    }

    /** Parse info.json from assets for copy/install. */
    static PackageInfo readPackageInfoFromAssets(Context context, String assetFolder) throws Exception {
        String folder = resolveCanonicalAssetFolder(context, assetFolder);
        try (InputStream in = context.getAssets().open(folder + "/info.json")) {
            String json = readAll(in);
            JSONObject o = new JSONObject(json);
            PackageInfo p = new PackageInfo();
            p.uuid = o.optString("uuid", "");
            p.packageFileName = o.optString("packageFileName", "");
            p.coverFileName = o.optString("cover", "");
            p.displayName = o.optString("name", folder);
            p.isPostPackage = o.optInt("isPostPackage", 0);
            p.kind = o.optInt("kind", 2);
            if (p.uuid.isEmpty()) throw new IllegalArgumentException("missing uuid in info.json");
            return p;
        }
    }

    static final class PackageInfo {
        String uuid;
        String packageFileName;
        /** Cover image file name inside the package folder (from {@code info.json} {@code cover}). */
        String coverFileName;
        String displayName;
        /** 1 = post/timeline-style package; may need folder install + different handling */
        int isPostPackage;
        int kind;
    }

    private static boolean assetExists(Context context, String assetPath) {
        if (assetPath == null || assetPath.isEmpty()) return false;
        try (InputStream in = context.getAssets().open(assetPath)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Nullable
    private static String firstExistingAssetPath(Context context, String folder, String[] fileNames) {
        for (String name : fileNames) {
            if (name == null || name.isEmpty()) continue;
            String p = folder + "/" + name;
            if (assetExists(context, p)) return p;
        }
        return null;
    }

    private static String readAll(InputStream in) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        return sb.toString();
    }
}
