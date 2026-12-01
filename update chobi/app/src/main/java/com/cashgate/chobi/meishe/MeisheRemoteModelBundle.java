package com.cashgate.chobi.meishe;

import android.content.Context;
import android.util.Log;

import com.cashgate.chobi.model.GetFilterResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Downloads Meishe human-detection model bundle to internal storage so we can remove large
 * assets/Models from APK.
 */
public final class MeisheRemoteModelBundle {

    private static final String TAG = "MeisheRemoteModels";
    private static final int TIMEOUT_SEC = 120;

    private static volatile GetFilterResponse.Models cachedModels;

    private MeisheRemoteModelBundle() {}

    public static void setFromApi(GetFilterResponse.Models models) {
        cachedModels = models;
    }

    public static File getLocalBundleDir(Context context) {
        return new File(context.getFilesDir(), "meishe_models/model_bundle");
    }

    /**
     * Returns absolute local path if downloaded; else null.
     */
    public static String localPathIfExists(Context context, String fileName) {
        if (context == null || fileName == null || fileName.isEmpty()) return null;
        File f = new File(getLocalBundleDir(context), fileName);
        return (f.exists() && f.length() > 0) ? f.getAbsolutePath() : null;
    }

    /**
     * Best-effort download of missing model files. Never throws — callers run from UI and
     * human-detection init paths; a failed download must fall back to bundled assets, not crash.
     */
    public static synchronized void ensureDownloaded(Context context) {
        if (context == null) return;
        try {
            GetFilterResponse.Models m = cachedModels;
            if (m == null || m.getModel_bundle() == null) {
                return;
            }
            File dir = getLocalBundleDir(context);
            if (!dir.exists() && !dir.mkdirs()) {
                Log.w(TAG, "ensureDownloaded: cannot mkdir " + dir);
                return;
            }

            Map<String, String> urlByName = urlsFromModelBundle(m.getModel_bundle());
            if (urlByName.isEmpty()) return;

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                    .writeTimeout(TIMEOUT_SEC, TimeUnit.SECONDS)
                    .build();

            for (Map.Entry<String, String> e : urlByName.entrySet()) {
                String fileName = e.getKey();
                String url = e.getValue();
                if (fileName == null || fileName.isEmpty() || url == null || url.isEmpty()) {
                    continue;
                }
                try {
                    downloadIfNeeded(client, url, new File(dir, fileName));
                } catch (IOException ex) {
                    Log.w(TAG, "model download failed: " + fileName, ex);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "ensureDownloaded failed", t);
        }
    }

    private static Map<String, String> urlsFromModelBundle(GetFilterResponse.ModelBundle b) {
        Map<String, String> out = new LinkedHashMap<>();
        add(out, b.getAdvancedbeaty());
        add(out, b.getFacecommon());
        add(out, b.getFakeface());
        add(out, b.getMs_avatar());
        add(out, b.getMs_eyecontour());
        add(out, b.getMs_face());
        add(out, b.getMs_hand_common());
        add(out, b.getMs_humansegment_medium());
        add(out, b.getMs_humansegment_small());
        add(out, b.getMs_skysegment());
        return out;
    }

    private static void add(Map<String, String> out, String url) {
        if (url == null || url.isEmpty()) return;
        String name = basename(url);
        if (name.isEmpty()) return;
        out.put(name, url);
    }

    private static String basename(String path) {
        int i = path.lastIndexOf('/');
        return i >= 0 ? path.substring(i + 1) : path;
    }

    private static void downloadIfNeeded(OkHttpClient client, String url, File out) throws IOException {
        if (client == null || out == null) return;
        if (url == null || url.isEmpty()) return;
        if (out.exists() && out.length() > 0) return;
        IOException last = null;
        for (String u : candidateUrls(url)) {
            try {
                Request req = new Request.Builder().url(u).get().build();
                try (Response resp = client.newCall(req).execute()) {
                    if (!resp.isSuccessful()) {
                        throw new IOException("HTTP " + resp.code() + " for " + u);
                    }
                    ResponseBody body = resp.body();
                    if (body == null) throw new IOException("empty body " + u);
                    try (InputStream in = body.byteStream(); FileOutputStream fos = new FileOutputStream(out)) {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
                        fos.flush();
                    }
                }
                Log.d(TAG, "downloaded model " + out.getName() + " (" + out.length() + "b)");
                return;
            } catch (IOException e) {
                last = e;
                if (out.exists()) {
                    // noinspection ResultOfMethodCallIgnored
                    out.delete();
                }
            }
        }
        if (last != null) throw last;
    }

    private static List<String> candidateUrls(String url) {
        List<String> out = new ArrayList<>();
        if (url == null || url.isEmpty()) return out;
        out.add(url);
        // If server ever returns without scheme, reuse the same logic as filter downloader.
        out.addAll(MeisheRemoteFilterDownloader.candidateUrlsForRelativePath(url));
        return out;
    }
}

