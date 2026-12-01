package com.cashgate.chobi.Zego.game;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cashgate.chobi.R;
import com.cashgate.chobi.model.GetSet;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class BaishunGamesBottomSheet extends BottomSheetDialogFragment {

    private static final String TAG = "BaishunGames";

    // ── Config constants ──────────────────────────────────────────────────────
    private static final String APP_CHANNEL = "chobi";
    private static final long   APP_ID      = 1001392325;
    private static final int    GSP         = 101;
    private static final String LANGUAGE    = "2";

    // ── Constructor args ──────────────────────────────────────────────────────
    private final String gameURL;   // absolute path to index.html OR https:// URL
    private final String userId;
    private final String tempCode;
    private final String roomId;
    private final String gameId;

    private WebView     webView;
    private FrameLayout gameLoader;
    private ImageView btnClose;


    public BaishunGamesBottomSheet(String gameURL, String userId,
                                   String tempCode, String roomId , String gameId) {
        this.gameURL  = gameURL;
        this.userId   = userId;
        this.tempCode = tempCode;
        this.roomId   = roomId;
        this.gameId   = gameId;
    }


    @SuppressLint("SetJavaScriptEnabled")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bottomsheet_game, container, false);
        webView    = view.findViewById(R.id.webView);
        gameLoader = view.findViewById(R.id.progressLay);
        btnClose = view.findViewById(R.id.btnClose);
        gameLoader.setVisibility(View.VISIBLE);
        setupWebView();
       // webView.post(() -> loadGame());
        btnClose.setOnClickListener(v -> dismiss());
        loadGame();

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (webView != null) {
            webView.stopLoading();
            webView.clearHistory();
            webView.removeAllViews();
            webView.destroy();
            webView = null;
        }
    }

    // ── WebView setup ─────────────────────────────────────────────────────────

    @SuppressLint({"SetJavaScriptEnabled", "ObsoleteSdkInt"})
    private void setupWebView() {
        WebSettings s = webView.getSettings();

        // JavaScript
        s.setJavaScriptEnabled(true);
        s.setDefaultTextEncodingName("UTF-8");

        // Storage
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setDatabasePath(requireContext().getFilesDir().getAbsolutePath());
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        // Media autoplay
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            s.setMediaPlaybackRequiresUserGesture(false);
        }

        // Viewport / zoom
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(true);

        // Multi-window (some games open popups)
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(true);

        // Rendering
        webView.setBackgroundColor(0x00000000); // transparent
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        webView.addJavascriptInterface(new NativeBridge(), "NativeBridge");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.d(TAG, "Page loaded: " + url);

                // Hide loader once page is ready
                if (gameLoader != null) {
                    gameLoader.setVisibility(View.GONE);
                }

                // FIX #2 — Inject shim AFTER page load so webkit bridge is
                //           available for games that prefer the iOS-style API.
                injectWebkitShim();
            }

            @Override
            public void onReceivedError(WebView view,
                                        WebResourceRequest request,
                                        android.webkit.WebResourceError error) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    Log.e(TAG, "WebView error: " + error.getDescription()
                            + " url=" + request.getUrl());
                }
                if (gameLoader != null) gameLoader.setVisibility(View.GONE);
            }
        });

        // Remote debugging via Chrome DevTools (disable before release)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
    }

    // ── Game loading ──────────────────────────────────────────────────────────

    private void loadGame() {
        if (gameURL == null || gameURL.isEmpty()) {
            Log.e(TAG, "loadGame: gameURL is null/empty");
            return;
        }

        if (gameURL.startsWith("http://") || gameURL.startsWith("https://")) {
            // Remote URL — load directly
            Log.d(TAG, "Loading remote game: " + gameURL);
            webView.loadUrl(gameURL);

        } else {

            File indexFile = new File(gameURL);

            if (!indexFile.exists()) {
                Log.e(TAG, "loadGame: index.html not found at " + gameURL);
                return;
            }

            String baseUrl = "file://" + indexFile.getParentFile().getAbsolutePath() + "/";
            String fileUrl = "file://" + indexFile.getAbsolutePath();
            Log.d(TAG, "Loading local game — fileUrl=" + fileUrl);
            Log.d(TAG, "baseUrl=" + baseUrl);
            webView.loadUrl(fileUrl);
        }
    }

    private void injectWebkitShim() {
        if (webView == null) return;

        // FIX #4 — Shim routes webkit calls → NativeBridge (not AndroidBridge)
        String shim =
                "(function(){"
                        + "  try {"
                        + "    if(!window.webkit) window.webkit = {};"
                        + "    if(!window.webkit.messageHandlers) window.webkit.messageHandlers = {};"
                        + "    var handlers = ['getConfig','destroy','gameRecharge','gameLoaded'];"
                        + "    handlers.forEach(function(name) {"
                        + "      window.webkit.messageHandlers[name] = {"
                        + "        postMessage: function(body) {"
                        + "          var str = (typeof body === 'string') ? body : JSON.stringify(body);"
                        // Route to the correctly-named NativeBridge
                        + "          if(typeof NativeBridge !== 'undefined' && NativeBridge[name]) {"
                        + "            NativeBridge[name](str);"        // direct call (preferred)
                        + "          } else {"
                        + "            console.warn('[Shim] NativeBridge.' + name + ' not found');"
                        + "          }"
                        + "        }"
                        + "      };"
                        + "    });"
                        + "    console.log('[Android] NativeBridge shim ready');"
                        + "  } catch(e) { console.error('[Android] shim error: ' + e); }"
                        + "})();";

        webView.evaluateJavascript(shim, result ->
                Log.d(TAG, "shim injected, result=" + result));
    }
    private class NativeBridge {
        @JavascriptInterface
        public void getConfig(String params) {
            Log.d(TAG, "getConfig called, params=" + params);
            try {
                JSONObject obj = new JSONObject(params);
                String jsFunName = obj.optString("jsCallback", "");

                if (jsFunName.isEmpty()) {
                    Log.w(TAG, "getConfig: jsCallback is empty, params=" + params);
                    return;
                }

                // Build gameConfig inner object
                JSONObject gameConfig = new JSONObject();
                gameConfig.put("sceneMode",    0);
                gameConfig.put("currencyIcon", "");

                // Build the full config object — matches GetConfigData in the doc
                JSONObject config = new JSONObject();
                config.put("appChannel",  APP_CHANNEL);
                config.put("appId",       APP_ID);
                config.put("userId",      safeStr(userId,   "default_user"));
                config.put("code",        safeStr(tempCode, ""));
                config.put("roomId",      safeStr(roomId,   "room_001"));
                config.put("gameMode",    "3");
                config.put("language",    LANGUAGE);
                config.put("gameConfig",  gameConfig);
                config.put("gsp", resolveGsp()); //new
                int gspValue = resolveGsp();
                //  Only set role for 109 (casual games)
                if (gspValue == 109) {
                    config.put("role", 0); //new
                }
                //  config.put("gsp", GSP); //old

                Log.d(TAG, "CONFIG → JS: " + config);

                // FIX #6 — Use loadUrl("javascript:...") as specified in the doc.
                //           evaluateJavascript can silently fail if the JS engine
                //           is not fully ready yet for config callbacks.
                callJsViaLoadUrl(jsFunName + "(" + config.toString() + ")");

            } catch (Exception e) {
                Log.e(TAG, "getConfig error: " + e.getMessage());
            }
        }

        /**
         * Called by the game when it wants to close itself.
         * Signature: NativeBridge.destroy(jsonString)
         */
        @JavascriptInterface
        public void destroy(String params) {
            Log.d(TAG, "destroy called");
            if (getActivity() == null) return;

            getActivity().runOnUiThread(() -> {
                if (webView != null) {
                    webView.stopLoading();
                    webView.loadUrl("about:blank");
                    webView.removeAllViews();
                    webView.setVisibility(View.GONE);
                }
                dismiss();
            });
        }

        /**
         * Called by the game to open the recharge/top-up flow.
         * Signature: NativeBridge.gameRecharge(jsonString)
         */
        @JavascriptInterface
        public void gameRecharge(String params) {
            Log.d(TAG, "gameRecharge called, params=" + params);
            // TODO: open your app's recharge/top-up screen here
        }

        /**
         * Called by the game once it has fully loaded and is ready to display.
         * Signature: NativeBridge.gameLoaded(jsonString)
         */
        @JavascriptInterface
        public void gameLoaded(String params) {
            Log.d(TAG, "gameLoaded ✅ params=" + params);
            // Optionally hide a loading spinner here
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (gameLoader != null) {
                    gameLoader.setVisibility(View.GONE);
                }
            });
        }
    }

    // ── JS call helpers ───────────────────────────────────────────────────────

    /**
     * Calls JS using loadUrl("javascript:...") — matches the doc spec.
     * Use this for config callbacks where timing matters most.
     */
    private void callJsViaLoadUrl(final String jsExpression) {
        if (webView == null) return;
        Log.d(TAG, "callJs → " + jsExpression);
        webView.post(() -> webView.loadUrl("javascript:" + jsExpression));
    }

    /**
     * Calls JS using evaluateJavascript — safer for modern usage,
     * returns a result via callback. Use this for walletUpdate etc.
     */
    private void callJsEval(final String jsExpression) {
        if (webView == null || getActivity() == null) return;
        Log.d(TAG, "callJsEval → " + jsExpression);
        getActivity().runOnUiThread(() ->
                webView.evaluateJavascript(jsExpression,
                        result -> Log.d(TAG, "JS result ← " + result)));
    }

    /**
     * Actively pushes a wallet balance update into the game.
     * Call this after a successful top-up from your app.
     */
    public void walletUpdate() {
        try {
            JSONObject p = new JSONObject();
            p.put("userId", safeStr(userId, ""));
            callJsViaLoadUrl("walletUpdate(" + p.toString() + ")");
        } catch (Exception e) {
            Log.e(TAG, "walletUpdate error: " + e.getMessage());
        }
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    private String safeStr(String value, String fallback) {
        return (value != null && !value.isEmpty()) ? value : fallback;
    }

    // ── Bottom sheet sizing ───────────────────────────────────────────────────

    @Override
    public void onStart() {
        super.onStart();

        BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
        if (dialog == null) return;

        FrameLayout bottomSheet =
                dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet == null) return;

       // bottomSheet.setBackgroundResource(R.drawable.bottom_sheet_white_bg);

        // ── Screen measurements ───────────────────────────────────────────────
        DisplayMetrics metrics = new DisplayMetrics();
        requireActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);

        int screenHeight = metrics.heightPixels;
        int halfHeight   = (int) (screenHeight * 0.70);  // collapsed = 50%
        int fullHeight   = (int) (screenHeight * 0.95);  // expanded  = 95%

        // Container must be tall enough for both states
        ViewGroup.LayoutParams lp = bottomSheet.getLayoutParams();
        lp.height = fullHeight;
        bottomSheet.setLayoutParams(lp);

        // ── Behaviour ─────────────────────────────────────────────────────────
        BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);

        behavior.setFitToContents(false);      // REQUIRED: enables peek + expanded states
        behavior.setPeekHeight(halfHeight);    // collapsed height = half screen
        behavior.setSkipCollapsed(false);      // keep collapsed as the half-screen stop
        behavior.setHideable(true);            // allow swipe-down-from-half → dismiss
        behavior.setDraggable(true);

        // Open at half screen
        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // ── State transitions ─────────────────────────────────────────────────
        //   swipe up   from half → full   (COLLAPSED  → EXPANDED)
        //   swipe down from full → half   (EXPANDED   → COLLAPSED)
        //   swipe down from half → close  (COLLAPSED  → HIDDEN → dismiss)
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View sheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    dismiss();
                }
            }
            @Override
            public void onSlide(@NonNull View sheet, float slideOffset) {
                // slideOffset: -1.0 (hidden) → 0.0 (collapsed/half) → 1.0 (expanded/full)
                // Optionally animate a drag-handle or overlay here
            }
        });
    }

    // Add this helper method anywhere in the class:
    private int resolveGsp() {
        try {
            if (gameId != null && gameId.startsWith("1")) {
                return 101;
            }
        } catch (Exception ignored) {}
        return 109;
    }

}