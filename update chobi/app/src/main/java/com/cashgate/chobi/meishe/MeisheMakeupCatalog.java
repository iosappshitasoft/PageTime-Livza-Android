package com.cashgate.chobi.meishe;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Lists packaged makeup from assets (see
 * {@code assets/meishemakeup_manifest.json}).
 * Each folder should contain {@code info.json} like Meishe downloads.
 */
public final class MeisheMakeupCatalog {
    private static final String TAG = "MeisheMakeupCatalog";
    private static final String MANIFEST = "meishemakeup_manifest.json";

    private MeisheMakeupCatalog() {
    }

    public static List<MeisheFilterCatalog.SheetRow> buildSheetRows(Context context) {
        List<MeisheFilterCatalog.SheetRow> rows = new ArrayList<>();
        rows.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));

        for (ManifestEntry e : readManifestEntries(context)) {
            String resolved = resolveCanonicalAssetFolder(context, e.folder);
            String label = null;
            String makeupName = null;
            String coverFileName = null;
            String coverPath = null;
            String lottiePath = null;
            try {
                try (InputStream in = context.getAssets().open(resolved + "/info.json")) {
                    String json = readAll(in);
                    JSONObject o = new JSONObject(json);
                    makeupName = o.optString("name", "");
                    coverFileName = o.optString("cover", "");
                }
                if (e.label != null && !e.label.isEmpty()) {
                    label = e.label;
                } else if (makeupName != null && !makeupName.isEmpty()) {
                    label = makeupName;
                } else {
                    label = resolved;
                }
                if (coverFileName != null && !coverFileName.isEmpty()) {
                    String p = resolved + "/" + coverFileName;
                    if (assetExists(context, p))
                        coverPath = p;
                }
                if (coverPath == null) {
                    coverPath = discoverFirstImageCover(context, resolved);
                }
                lottiePath = firstExistingAssetPath(context, resolved,
                        new String[] { "sheet_preview.json", "preview.json", "lottie.json" });
            } catch (Exception ex) {
                Log.w(TAG, "preview paths for " + resolved + ": " + ex.getMessage());
                if (label == null)
                    label = resolved;
            }
            String value = "meishemakeup:" + resolved;
            rows.add(new MeisheFilterCatalog.SheetRow(label, value, true, coverPath, lottiePath, null));
        }

        return rows;
    }

    private static final class ManifestEntry {
        final String folder;
        final String label;

        ManifestEntry(String folder, String label) {
            this.folder = folder;
            this.label = label;
        }
    }

    /**
     * All makeup pack folders from meishemakeup_manifest.json, resolved to real
     * asset paths.
     * Used by MeisheEffectsHelper.preloadMakeupPackagesInBackground().
     */
    public static List<String> getResolvedMakeupFolderPaths(Context context) {
        List<String> out = new ArrayList<>();
        for (ManifestEntry e : readManifestEntries(context)) {
            if (e.folder == null || e.folder.isEmpty())
                continue;
            out.add(resolveCanonicalAssetFolder(context, e.folder));
        }
        return out;
    }

    private static List<ManifestEntry> readManifestEntries(Context context) {
        try (InputStream in = context.getAssets().open(MANIFEST)) {
            String json = readAll(in);
            JSONArray arr = new JSONArray(json);
            List<ManifestEntry> out = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null)
                    continue;
                String folder = o.optString("folder", "");
                if (folder.isEmpty())
                    continue;
                String label = o.optString("label", "");
                if (label.isEmpty())
                    label = null;
                out.add(new ManifestEntry(folder, label));
            }
            return out;
        } catch (Exception e) {
            Log.w(TAG, "makeup manifest missing/invalid: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Resolves the real assets path for a makeup pack.
     * Handles nested paths (makeup/eye/gypsy_eyelash), dotted names
     * (makeup.eye.gypsy_eyelash),
     * and case-insensitive root matching.
     */
    public static String resolveCanonicalAssetFolder(Context context, String preferred) {
        if (preferred == null || preferred.isEmpty())
            return preferred;
        String withInfo = resolvePackFolderHavingInfoJson(context, preferred);
        if (withInfo != null)
            return withInfo;
        if (preferred.startsWith("makeup.eyelash.")) {
            String suffix = preferred.substring("makeup.eyelash.".length());
            String underEyelash = "makeup/eyelash/" + suffix;
            if (assetExists(context, underEyelash + "/info.json"))
                return underEyelash;
            if (assetExists(context, "makeup/eye/gypsy_eyelash/info.json"))
                return "makeup/eye/gypsy_eyelash";
        }
        if (!preferred.contains("/")) {
            try {
                String[] roots = context.getAssets().list("");
                if (roots != null) {
                    String pl = preferred.toLowerCase(Locale.ROOT);
                    for (String name : roots) {
                        if (name != null && name.toLowerCase(Locale.ROOT).equals(pl))
                            return name;
                    }
                }
            } catch (IOException e) {
                Log.w(TAG, "list(\"\") failed: " + e.getMessage());
            }
        }
        return preferred;
    }

    @Nullable
    private static String resolvePackFolderHavingInfoJson(Context context, String preferred) {
        if (preferred == null || preferred.isEmpty())
            return null;
        if (assetExists(context, preferred + "/info.json"))
            return preferred;
        if (preferred.contains("/")) {
            String dotted = preferred.replace('/', '.');
            if (!dotted.equals(preferred) && assetExists(context, dotted + "/info.json"))
                return dotted;
        } else if (preferred.contains(".")) {
            String slashed = preferred.replace('.', '/');
            if (!slashed.equals(preferred) && assetExists(context, slashed + "/info.json"))
                return slashed;
        }
        return null;
    }

    static String readPackageDisplayName(Context context, String assetFolder) {
        String folder = resolveCanonicalAssetFolder(context, assetFolder);
        try (InputStream in = context.getAssets().open(folder + "/info.json")) {
            String json = readAll(in);
            JSONObject o = new JSONObject(json);
            String name = o.optString("name", "");
            if (!name.isEmpty())
                return name;
            return folder;
        } catch (Exception e) {
            Log.w(TAG, "info.json read failed for " + folder + ": " + e.getMessage());
            return folder;
        }
    }

    @Nullable
    private static String discoverFirstImageCover(Context context, String folder) {
        try {
            String[] names = context.getAssets().list(folder);
            if (names == null)
                return null;
            for (String n : names) {
                if (n == null)
                    continue;
                String lower = n.toLowerCase(Locale.ROOT);
                if (lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                        || lower.endsWith(".webp")) {
                    String p = folder + "/" + n;
                    if (assetExists(context, p))
                        return p;
                }
            }
        } catch (IOException e) {
            Log.w(TAG, "discoverFirstImageCover: " + e.getMessage());
        }
        return null;
    }

    private static boolean assetExists(Context context, String assetPath) {
        if (assetPath == null || assetPath.isEmpty())
            return false;
        try (InputStream in = context.getAssets().open(assetPath)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Nullable
    private static String firstExistingAssetPath(Context context, String folder, String[] fileNames) {
        for (String name : fileNames) {
            if (name == null || name.isEmpty())
                continue;
            String p = folder + "/" + name;
            if (assetExists(context, p))
                return p;
        }
        return null;
    }

    private static String readAll(InputStream in) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null)
            sb.append(line);
        return sb.toString();
    }
}