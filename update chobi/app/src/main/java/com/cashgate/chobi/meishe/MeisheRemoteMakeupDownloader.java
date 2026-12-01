package com.cashgate.chobi.meishe;

import android.content.Context;
import android.util.Log;

import com.cashgate.chobi.model.GetFilterResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Downloads Meishe makeup package files from API URLs into app files dir.
 * Expected files: *.makeup, *.lic, info.json, makeup.json, extra.json, preview images.
 */
public final class MeisheRemoteMakeupDownloader {

    private static final String TAG = "MeisheRemoteMakeupDl";
    private static final int TIMEOUT_SEC = 120;

    /**
     * One lock per API makeup key — not one global lock. A global {@code synchronized} on this
     * class was blocking the user's selected pack download while background preload downloaded
     * unrelated packs, causing multi-second "first makeup" delay.
     */
    private static final ConcurrentHashMap<String, Object> DOWNLOAD_LOCKS = new ConcurrentHashMap<>();

    private static Object downloadLockForItem(GetFilterResponse.FilterItem item) {
        String key = MeisheRemoteMakeupRegistry.keyFor(item);
        if (key == null || key.isEmpty()) {
            key = "_unknown";
        }
        return DOWNLOAD_LOCKS.computeIfAbsent(key, k -> new Object());
    }

    private MeisheRemoteMakeupDownloader() {
    }

    public static File getLocalRootDir(Context context, GetFilterResponse.FilterItem item) {
        String key = MeisheRemoteMakeupRegistry.keyFor(item);
        if (key == null) key = "";
        key = key.replaceAll("[^A-Za-z0-9._-]+", "_");
        return new File(context.getFilesDir(), "meishemakeup_remote/" + key);
    }

    public static void ensureDownloaded(Context context, GetFilterResponse.FilterItem item) throws IOException {
        if (context == null) throw new IOException("context null");
        if (item == null) throw new IOException("item null");

        synchronized (downloadLockForItem(item)) {
            File root = getLocalRootDir(context, item);
            if (!root.exists() && !root.mkdirs()) {
                throw new IOException("cannot mkdir " + root);
            }

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                    .writeTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                    .build();

            // Core package + license
            downloadIfNeeded(client, item.getMakeup_path(), root);
            downloadIfNeeded(client, item.getLicense_path(), root);

            // Metadata/config (optional but useful)
            downloadIfNeeded(client, item.getJson2_path(), root);       // info.json
            downloadIfNeeded(client, item.getMakeup_json_path(), root); // makeup.json
            downloadIfNeeded(client, item.getExtra_json_path(), root);  // extra.json
            downloadIfNeeded(client, item.getJson1_path(), root);       // package json (if server uses it)

            // Thumbnail/preview
            downloadIfNeeded(client, item.getImage_path(), root);
        }
    }

    private static void downloadIfNeeded(OkHttpClient client, String url, File destDir) throws IOException {
        if (url == null || url.isEmpty()) return;
        String name = new File(url).getName();
        if (name.isEmpty()) return;
        File out = new File(destDir, name);
        if (out.exists() && out.length() > 0) return;

        try {
            Request req = new Request.Builder().url(url).get().build();
            try (Response resp = client.newCall(req).execute()) {
                if (!resp.isSuccessful()) {
                    throw new IOException("HTTP " + resp.code() + " for " + url);
                }
                ResponseBody body = resp.body();
                if (body == null) throw new IOException("empty body " + url);
                try (InputStream in = body.byteStream(); FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
                    fos.flush();
                }
            }
            Log.d(TAG, "downloaded " + name + " (" + out.length() + "b)");
        } catch (IOException e) {
            if (out.exists()) {
                // noinspection ResultOfMethodCallIgnored
                out.delete();
            }
            throw e;
        }
    }
}

