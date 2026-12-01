package com.cashgate.chobi.meishe;

import android.content.Context;
import android.util.Log;

import com.cashgate.chobi.model.GetFilterResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.Constants;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Downloads Meishe filter package files from API-relative paths into app files dir and writes
 * {@code info.json} compatible with {@link MeisheEffectsHelper} install flow.
 */
public final class MeisheRemoteFilterDownloader {

    private static final String TAG = "MeisheRemoteDl";
    private static final int TIMEOUT_SEC = 120;

    private MeisheRemoteFilterDownloader() {
    }

    public static String sanitizeFolderKey(String folder) {
        if (folder == null) {
            return "unknown";
        }
        // Make safe for internal storage directory names (folder may be a full URL in new API).
        return folder.replaceAll("[^A-Za-z0-9._-]+", "_");
    }

    public static File getLocalRootDir(Context context, GetFilterResponse.FilterItem item) {
        String keyRaw = "";
        if (item != null) {
            if (item.get_id() != null && !item.get_id().isEmpty()) {
                keyRaw = item.get_id();
            } else if (item.getFolder() != null) {
                keyRaw = item.getFolder();
            }
        }
        String key = sanitizeFolderKey(keyRaw);
        return new File(context.getFilesDir(), "meishefilters_remote/" + key);
    }

    /**
     * Builds ordered candidate URLs for a server path like {@code filters/foo/effect.videofx}.
     * Static filter assets are usually <strong>not</strong> under {@code /api/}; we try site root first.
     */
    public static List<String> candidateUrlsForRelativePath(String relativeOrAbsolute) {
        List<String> out = new ArrayList<>();
        if (relativeOrAbsolute == null || relativeOrAbsolute.isEmpty()) {
            return out;
        }
        String p = relativeOrAbsolute.trim();
        if (p.startsWith("http://") || p.startsWith("https://")) {
            out.add(p);
            return out;
        }
        String path = p.startsWith("/") ? p.substring(1) : p;

        Set<String> bases = new LinkedHashSet<>();
        try {
            String site = "https://d2bocnify50str.cloudfront.net/";
            addTrailingSlashBase(bases, site);
        } catch (Throwable ignored) {
        }
        addTrailingSlashBase(bases, siteRootFromApiUrl("https://d2bocnify50str.cloudfront.net/"));
        addTrailingSlashBase(bases, "https://d2bocnify50str.cloudfront.net/");
        addTrailingSlashBase(bases, "https://d2bocnify50str.cloudfront.net/");

        for (String base : bases) {
            out.add(base + path);
        }
        return out;
    }

    private static void addTrailingSlashBase(Set<String> bases, String base) {
        if (base == null || base.isEmpty()) {
            return;
        }
        String b = base.trim();
        if (b.isEmpty()) {
            return;
        }
        if (!b.endsWith("/")) {
            b = b + "/";
        }
        bases.add(b);
    }

    /**
     * {@code https://dev.chobi.live/api/} → {@code https://dev.chobi.live/}
     */
    private static String siteRootFromApiUrl(String apiUrl) {
        if (apiUrl == null || apiUrl.isEmpty()) {
            return null;
        }
        String u = apiUrl.trim();
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        if (u.endsWith("/api")) {
            return u.substring(0, u.length() - 4) + "/";
        }
        return null;
    }

    /** First candidate (for thumbnails / simple previews). */
    public static String toAbsoluteUrl(String relativeOrAbsolute) {
        List<String> c = candidateUrlsForRelativePath(relativeOrAbsolute);
        return c.isEmpty() ? null : c.get(0);
    }

    /**
     * Download all package files if missing; write {@code info.json} for Meishe pipeline.
     */
    public static synchronized void ensureDownloaded(Context context, GetFilterResponse.FilterItem item)
            throws IOException {
        if (item == null) {
            throw new IOException("filter item null");
        }
        File root = getLocalRootDir(context, item);
        if (!root.exists() && !root.mkdirs()) {
            throw new IOException("cannot mkdir " + root);
        }

        OkHttpClient client = buildClient();
        downloadIfNeeded(client, item.getVideofx_path(), root);
        downloadIfNeeded(client, item.getLicense_path(), root);
        downloadIfNeeded(client, item.getJson1_path(), root);
        downloadIfNeeded(client, item.getJson2_path(), root);
        downloadIfNeeded(client, item.getImage_path(), root);
        downloadIfNeeded(client, item.getVideo_path(), root);
        downloadIfNeeded(client, item.getFacesmash_path(), root);
        downloadBeautyFallbackVideoFxIfNeeded(client, item, root);

        writeInfoJson(root, item);
    }

    /**
     * Some Beauty API rows do not send {@code videofx_path} even though package files exist in
     * {@code folder}. Build deterministic candidates and try downloading a .videofx so preview apply
     * path can work exactly like normal remote filters.
     */
    private static void downloadBeautyFallbackVideoFxIfNeeded(
            OkHttpClient client,
            GetFilterResponse.FilterItem item,
            File root) {
        if (root == null || !root.isDirectory()) {
            return;
        }
        if (findFirstFileWithSuffix(root, ".videofx") != null) {
            return;
        }
        for (String candidatePath : collectVideoFxCandidatePaths(item)) {
            try {
                downloadIfNeeded(client, candidatePath, root);
            } catch (Throwable t) {
                Log.w(TAG, "beauty videofx candidate failed: " + candidatePath + " :: " + t.getMessage());
            }
            if (findFirstFileWithSuffix(root, ".videofx") != null) {
                return;
            }
        }
    }

    private static List<String> collectVideoFxCandidatePaths(GetFilterResponse.FilterItem item) {
        List<String> out = new ArrayList<>();
        if (item == null) {
            return out;
        }

        // Explicit value is always first.
        if (item.getVideofx_path() != null && !item.getVideofx_path().isEmpty()) {
            out.add(item.getVideofx_path());
        }

        String folder = item.getFolder();
        if (folder == null || folder.isEmpty()) {
            return out;
        }
        String folderPath = folder.trim();
        if (!folderPath.endsWith("/")) {
            folderPath = folderPath + "/";
        }

        LinkedHashSet<String> names = new LinkedHashSet<>();
        String fromJson = stripExt(basename(item.getJson1_path()));
        String fromLic = stripExt(basename(item.getLicense_path()));
        String fromFolder = stripExt(basename(folder));
        if (!fromJson.isEmpty()) {
            names.add(fromJson + ".videofx");
            names.add(fromJson + ".1.videofx");
        }
        if (!fromLic.isEmpty()) {
            names.add(fromLic + ".videofx");
        }
        if (!fromFolder.isEmpty()) {
            names.add(fromFolder + ".videofx");
        }

        for (String name : names) {
            out.add(folderPath + name);
        }
        return out;
    }

    private static String stripExt(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        int i = name.lastIndexOf('.');
        if (i <= 0) {
            return name;
        }
        return name.substring(0, i);
    }

    private static File findFirstFileWithSuffix(File dir, String suffix) {
        if (dir == null || !dir.isDirectory() || suffix == null) {
            return null;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }
        for (File f : files) {
            if (f != null && f.isFile() && f.getName().endsWith(suffix)) {
                return f;
            }
        }
        return null;
    }

    private static OkHttpClient buildClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request orig = chain.request();
                    Request.Builder b = orig.newBuilder();
                    String token = GetSet.getAuthToken();
                    if (token != null && !token.isEmpty()) {
                        b.addHeader(Constants.TAG_AUTHORIZATION, token);
                    }
                    String uid = GetSet.getUserId();
                    if (uid != null && !uid.isEmpty()) {
                        b.addHeader(Constants.TAG_USER_ID, uid);
                    }
                    return chain.proceed(b.build());
                })
                .build();
    }

    private static void downloadIfNeeded(OkHttpClient client, String relativePath, File destDir)
            throws IOException {
        if (relativePath == null || relativePath.isEmpty()) {
            return;
        }
        String name = new File(relativePath).getName();
        if (name.isEmpty()) {
            return;
        }
        File out = new File(destDir, name);
        if (out.exists() && out.length() > 0) {
            return;
        }
        List<String> urls = candidateUrlsForRelativePath(relativePath);
        if (urls.isEmpty()) {
            return;
        }
        IOException last = null;
        for (String url : urls) {
            try {
                Request req = new Request.Builder().url(url).get().build();
                try (Response resp = client.newCall(req).execute()) {
                    if (!resp.isSuccessful()) {
                        throw new IOException("HTTP " + resp.code() + " for " + url);
                    }
                    ResponseBody body = resp.body();
                    if (body == null) {
                        throw new IOException("empty body " + url);
                    }
                    try (InputStream in = body.byteStream();
                         FileOutputStream fos = new FileOutputStream(out)) {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            fos.write(buf, 0, n);
                        }
                        fos.flush();
                    }
                }
                Log.d(TAG, "downloaded " + name + " (" + out.length() + "b) from " + url);
                return;
            } catch (IOException e) {
                last = e;
                Log.w(TAG, "download try failed: " + e.getMessage());
                if (out.exists()) {
                    // noinspection ResultOfMethodCallIgnored
                    out.delete();
                }
            }
        }
        if (last != null) {
            throw new IOException("All bases failed for " + relativePath + " (tried " + urls.size() + " URL(s))", last);
        }
    }

    private static void writeInfoJson(File root, GetFilterResponse.FilterItem item) throws IOException {
        String videofxName = basename(item.getVideofx_path());
        String coverName = basename(item.getImage_path());
        String uuid = readUuidFromJson1(root, item);
        if (uuid == null || uuid.isEmpty()) {
            uuid = UUID.nameUUIDFromBytes((item.getFolder() + "|" + videofxName).getBytes(StandardCharsets.UTF_8))
                    .toString()
                    .toUpperCase(Locale.ROOT);
        }

        int isPost = 0;
        int kind = 2;
        try {
            String j1 = basename(item.getJson1_path());
            if (j1 != null && !j1.isEmpty()) {
                File f = new File(root, j1);
                if (f.exists()) {
                    String s = readSmallFile(f);
                    JSONObject o = new JSONObject(s);
                    isPost = o.optInt("isPostPackage", o.optInt("is_post_package", 0));
                    kind = o.optInt("kind", 2);
                }
            }
        } catch (Exception ignored) {
        }

        JSONObject info = new JSONObject();
        try {
            info.put("uuid", uuid);
            info.put("packageFileName", videofxName != null ? videofxName : "");
            info.put("name", item.getName() != null ? item.getName() : "");
            if (coverName != null && !coverName.isEmpty()) {
                info.put("cover", coverName);
            }
            info.put("isPostPackage", isPost);
            info.put("kind", kind);
        } catch (Exception e) {
            throw new IOException(e);
        }

        File out = new File(root, "info.json");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(info.toString().getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
        Log.d(TAG, "wrote info.json uuid=" + uuid + " pkg=" + videofxName);
    }

    private static String readUuidFromJson1(File root, GetFilterResponse.FilterItem item) {
        try {
            String j1 = basename(item.getJson1_path());
            if (j1 == null || j1.isEmpty()) {
                return null;
            }
            File f = new File(root, j1);
            if (!f.exists()) {
                return null;
            }
            String s = readSmallFile(f);
            JSONObject o = new JSONObject(s);
            String u = o.optString("uuid", "");
            if (!u.isEmpty()) {
                return u;
            }
            u = o.optString("packageUuid", "");
            if (!u.isEmpty()) {
                return u;
            }
            u = o.optString("fxPackageUuid", "");
            if (!u.isEmpty()) {
                return u;
            }
            for (String key : new String[]{"packageId", "fxPackageId", "assetPackageId", "asset_package_id"}) {
                u = o.optString(key, "");
                if (!u.isEmpty()) {
                    return u;
                }
            }
            JSONObject inner = o.optJSONObject("info");
            if (inner != null) {
                u = inner.optString("uuid", "");
                if (!u.isEmpty()) {
                    return u;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String basename(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        int i = path.lastIndexOf('/');
        return i >= 0 ? path.substring(i + 1) : path;
    }

    private static String readSmallFile(File f) throws IOException {
        try (FileInputStream in = new FileInputStream(f);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toString(StandardCharsets.UTF_8.name());
        }
    }
}
