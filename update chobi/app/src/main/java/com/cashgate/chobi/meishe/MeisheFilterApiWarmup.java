package com.cashgate.chobi.meishe;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.cashgate.chobi.model.GetFilterResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * When Start Live opens: fetch filter API, fill registries, and background-download / install
 * remote .makeup packs so the first tap is apply-only. Uses auth backoff + deduped network calls.
 */
public final class MeisheFilterApiWarmup {

    private static final String TAG = "MeisheFilterApiWarmup";

    /** Max remote makeup items to pre-install (order: Lip, Eyeliner, …). */
    public static final int DEFAULT_PRELOAD_MAX_ITEMS = 64;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final AtomicBoolean sFetchInFlight = new AtomicBoolean(false);




    public interface PrefetchReadyCallback {
        void onReady();
    }

    private static volatile PrefetchReadyCallback sPendingReadyCallback = null;

    public static void setPrefetchReadyCallback(PrefetchReadyCallback cb) {
        sPendingReadyCallback = cb;
    }


    /**
     * Large getfilters JSON → registry rebuild + preload scheduling must not run on the main thread
     * (Retrofit {@code enqueue} delivers {@code onResponse} on the UI thread by default).
     */
    private static final ExecutorService sPrefetchApplyExecutor =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MeisheFilterPrefetchApply");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });

    /** Building OkHttp/Retrofit + {@code enqueue} must not run on the main thread. */
    private static final ExecutorService sPrefetchKickExecutor =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MeisheFilterPrefetchKick");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });

    private static final String[] MAKEUP_PRELOAD_CATEGORY_ORDER = {
            "Lip",
            "Eyeliner",
            "Eyeshadow",
            "Eyebrow",
            "Eyelash",
            "Blusher",
            "Brighten",
            "Shadow",
            "Eyeball"
    };

    private static final class MakeupApiOrderRow {
        final String categoryTitle;
        final GetFilterResponse.FilterItem item;

        MakeupApiOrderRow(String categoryTitle, GetFilterResponse.FilterItem item) {
            this.categoryTitle = categoryTitle != null ? categoryTitle : "";
            this.item = item;
        }
    }

    private MeisheFilterApiWarmup() {
    }

    private static boolean hasAuthCredentials() {
        String uid = GetSet.getUserId();
        String tok = GetSet.getAuthToken();
        return !TextUtils.isEmpty(uid) && !TextUtils.isEmpty(tok);
    }

    private static boolean makeupCategoryTitleMatches(String apiTitle, String wanted) {
        if (apiTitle == null || wanted == null) {
            return false;
        }
        String t = apiTitle.trim().toLowerCase(Locale.US);
        String w = wanted.trim().toLowerCase(Locale.US);
        if (t.equals(w)) {
            return true;
        }
        if (t.startsWith(w)) {
            return true;
        }
        if (w.endsWith("s") && t.equals(w.substring(0, w.length() - 1))) {
            return true;
        }
        if (t.endsWith("s") && w.equals(t.substring(0, t.length() - 1))) {
            return true;
        }
        return false;
    }

    private static List<GetFilterResponse.FilterItem> prioritizeMakeupItemsForPreload(
            List<MakeupApiOrderRow> rows) {
        List<GetFilterResponse.FilterItem> out = new ArrayList<>();
        if (rows == null || rows.isEmpty()) {
            return out;
        }
        HashSet<String> seen = new HashSet<>();
        for (String wanted : MAKEUP_PRELOAD_CATEGORY_ORDER) {
            for (MakeupApiOrderRow row : rows) {
                if (row.item == null) {
                    continue;
                }
                if (!makeupCategoryTitleMatches(row.categoryTitle, wanted)) {
                    continue;
                }
                String k = MeisheRemoteMakeupRegistry.keyFor(row.item);
                if (k == null || k.isEmpty() || seen.contains(k)) {
                    continue;
                }
                seen.add(k);
                out.add(row.item);
            }
        }
        for (MakeupApiOrderRow row : rows) {
            if (row.item == null) {
                continue;
            }
            String k = MeisheRemoteMakeupRegistry.keyFor(row.item);
            if (k != null && !k.isEmpty() && !seen.contains(k)) {
                seen.add(k);
                out.add(row.item);
            }
        }
        return out;
    }

    /**
     * Registers remote filters/makeup and starts {@link MeisheEffectsHelper#preloadRemoteMakeupPackagesAsync}.
     * Also used when the filter bottom sheet loads (it rebuilds UI separately).
     */
    public static void applyResponseForRegistriesAndPreload(Context app, GetFilterResponse body) {
        if (app == null || body == null || !"true".equalsIgnoreCase(body.getStatus())
                || body.getResult() == null) {
            return;
        }
        MeisheRemoteModelBundle.setFromApi(body.getModels());
        MeisheRemoteFilterRegistry.clear();
        MeisheRemoteMakeupRegistry.clear();

        List<MakeupApiOrderRow> makeupBuildOrderForPreload = new ArrayList<>();
        for (GetFilterResponse.ResultBlock block : body.getResult()) {
            if (block == null || block.getFilters() == null) {
                continue;
            }
            for (GetFilterResponse.FilterGroup group : block.getFilters()) {
                if (group == null || group.getResult() == null) {
                    continue;
                }
                for (GetFilterResponse.FilterItem item : group.getResult()) {
                    if (item == null) {
                        continue;
                    }
                    String key = MeisheRemoteFilterRegistry.keyFor(item);
                    if (key == null || key.isEmpty()) {
                        continue;
                    }
                    MeisheRemoteFilterRegistry.register(item);
                }
            }
        }
        for (GetFilterResponse.ResultBlock block : body.getResult()) {
            if (block == null || block.getMakeup() == null) {
                continue;
            }
            for (GetFilterResponse.MakeupGroup group : block.getMakeup()) {
                if (group == null || group.getResult() == null) {
                    continue;
                }
                String title = group.getTitle() != null ? group.getTitle().trim() : "";
                if (title.isEmpty()) {
                    title = "Makeup";
                }
                for (GetFilterResponse.FilterItem item : group.getResult()) {
                    if (item == null) {
                        continue;
                    }
                    String key = MeisheRemoteMakeupRegistry.keyFor(item);
                    if (key == null || key.isEmpty()) {
                        continue;
                    }
                    MeisheRemoteMakeupRegistry.register(item);
                    makeupBuildOrderForPreload.add(new MakeupApiOrderRow(title, item));
                }
            }
        }
        if (makeupBuildOrderForPreload.isEmpty()) {
            Log.d(TAG, "applyResponse: no makeup groups in API body");
            return;
        }
        final List<GetFilterResponse.FilterItem> prioritized =
                prioritizeMakeupItemsForPreload(makeupBuildOrderForPreload);
        final Context appCtx = app.getApplicationContext();
        try {
            MeisheEffectsHelper.getInstance().preloadRemoteMakeupPackagesAsync(
                    appCtx,
                    prioritized,
                    DEFAULT_PRELOAD_MAX_ITEMS);
            Log.d(TAG, "preload queued count=" + prioritized.size()
                    + " (cap=" + DEFAULT_PRELOAD_MAX_ITEMS + ")");
        } catch (Throwable t) {
            Log.w(TAG, "preload start: " + t.getMessage());
        }

        PrefetchReadyCallback cb = sPendingReadyCallback;
        if (cb != null) {
            sPendingReadyCallback = null;
            MAIN_HANDLER.post(cb::onReady);
        }
    }

    /**
     * May be called from any thread; actual client build + {@code enqueue} run on
     * {@link #sPrefetchKickExecutor}.
     */
    private static void startFetchIfIdle(@NonNull final Context app) {
        sPrefetchKickExecutor.execute(() -> performFetchIfIdleOnKickThread(app));
    }

    private static void performFetchIfIdleOnKickThread(@NonNull final Context app) {
        if (!sFetchInFlight.compareAndSet(false, true)) {
            Log.d(TAG, "prefetch: skip (request already in flight)");
            return;
        }
        try {
            ApiInterface api = ApiClient.INSTANCE.getLightClient(app).create(ApiInterface.class);
            api.GetFiltersApi().enqueue(new Callback<GetFilterResponse>() {
                @Override
                public void onResponse(
                        @NonNull Call<GetFilterResponse> call,
                        @NonNull Response<GetFilterResponse> response) {
                    if (!response.isSuccessful()) {
                        sFetchInFlight.set(false);
                        Log.w(TAG, "prefetch HTTP " + response.code());
                        return;
                    }
                    final GetFilterResponse body = response.body();
                    try {
                        sPrefetchApplyExecutor.execute(() -> {
                            try {
                                applyResponseForRegistriesAndPreload(app, body);
                                Log.d(TAG, "prefetch OK filters=" + MeisheRemoteFilterRegistry.size()
                                        + " makeup=" + MeisheRemoteMakeupRegistry.size());
                            } catch (Throwable t) {
                                Log.w(TAG, "prefetch apply: " + t.getMessage());
                            } finally {
                                sFetchInFlight.set(false);
                            }
                        });
                    } catch (Throwable t) {
                        sFetchInFlight.set(false);
                        Log.w(TAG, "prefetch queue apply: " + t.getMessage());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<GetFilterResponse> call, @NonNull Throwable t) {
                    sFetchInFlight.set(false);
                    Log.w(TAG, "prefetch network: " + t.getMessage());
                    // Unblock any waiting UI even on failure
                    PrefetchReadyCallback cb = sPendingReadyCallback;
                    if (cb != null) {
                        sPendingReadyCallback = null;
                        MAIN_HANDLER.post(cb::onReady);
                    }
                }
            });
        } catch (Throwable t) {
            sFetchInFlight.set(false);
            Log.w(TAG, "prefetch: " + t.getMessage());
        }
    }

    /**
     * If login headers were not ready on first open, retry after stream token / auth refresh.
     */
    public static void notifyCredentialsMayBeReady(Context context) {
        final Context app = context == null ? null : context.getApplicationContext();
        if (app == null) {
            return;
        }
        MAIN_HANDLER.postDelayed(() -> {
            if (!MeisheRemoteMakeupRegistry.isEmpty()) {
                return;
            }
            Log.d(TAG, "credentials may be ready — retry prefetch if makeup registry empty");
            startFetchIfIdle(app);
        }, 200L);
    }

    private static void scheduleAuthBackoffPrefetch(@NonNull final Context app, final int step) {
        final int maxSteps = 8;
        if (step > maxSteps) {
            Log.w(TAG, "prefetch: auth still missing after backoff — trying fetch anyway");
            startFetchIfIdle(app);
            return;
        }
        long delayMs = 320L * step;
        MAIN_HANDLER.postDelayed(() -> {
            if (hasAuthCredentials()) {
                startFetchIfIdle(app);
            } else {
                Log.d(TAG, "prefetch: waiting for auth (step " + step + "/" + maxSteps + ")");
                scheduleAuthBackoffPrefetch(app, step + 1);
            }
        }, delayMs);
    }

    private static void scheduleEmptyRegistryRetries(@NonNull final Context app) {
        MAIN_HANDLER.postDelayed(() -> maybeRetryIfMakeupRegistryEmpty(app, "4s"), 4000L);
        MAIN_HANDLER.postDelayed(() -> maybeRetryIfMakeupRegistryEmpty(app, "10s"), 10000L);
    }

    private static void maybeRetryIfMakeupRegistryEmpty(@NonNull Context app, String label) {
        if (!MeisheRemoteMakeupRegistry.isEmpty()) {
            return;
        }
        Log.d(TAG, "prefetch retry @" + label + " (makeup registry still empty)");
        startFetchIfIdle(app);
    }

    /**
     * Call from {@code StartLiveFragment} right after {@code setupMeishe()} so .makeup packs install
     * while the user sees preview. Waits briefly for auth headers, dedupes requests, retries if API
     * returned no makeup entries.
     */
    public static void scheduleLiveStartMakeupPrefetch(Context context) {
        final Context app = context == null ? null : context.getApplicationContext();
        if (app == null) {
            return;
        }
        sPrefetchKickExecutor.execute(() -> {
            if (hasAuthCredentials()) {
                performFetchIfIdleOnKickThread(app);
            } else {
                Log.d(TAG, "prefetch: auth not ready — scheduling backoff");
                MAIN_HANDLER.post(() -> scheduleAuthBackoffPrefetch(app, 1));
            }
            MAIN_HANDLER.post(() -> scheduleEmptyRegistryRetries(app));
        });
    }

    /** @deprecated Use {@link #scheduleLiveStartMakeupPrefetch(Context)} */
    @Deprecated
    public static void enqueueFetchForLivePreview(Context context) {
        scheduleLiveStartMakeupPrefetch(context);
    }
}
