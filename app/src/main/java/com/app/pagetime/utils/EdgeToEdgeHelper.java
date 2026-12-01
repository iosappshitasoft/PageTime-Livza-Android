package com.app.pagetime.utils;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.app.pagetime.R;

/**
 * Handles Android 15+ edge-to-edge display and applies system bar insets so
 * content does not overlap the status bar or navigation bar.
 */
public final class EdgeToEdgeHelper {

    private static final String FIREBASE_UI_AUTH_PACKAGE = "com.firebase.ui.auth";

    private EdgeToEdgeHelper() {
    }

    public static boolean isEdgeToEdgeRequired() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM;
    }

    public static void setupActivity(Activity activity) {
        if (!isEdgeToEdgeRequired()) {
            return;
        }

        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        activity.getWindow().setStatusBarColor(
                ContextCompat.getColor(activity, R.color.colorBgBlack));
        activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activity.getWindow().setNavigationBarContrastEnforced(false);
        }
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                activity.getWindow(), activity.getWindow().getDecorView());
        if (controller != null) {
            // false = dark background, light/white icons; true = light background, dark/black icons
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }
    }

    /**
     * Live screens draw full-bleed video. On Android 15+ the system no longer
     * reserves the status bar and navigation bar, so the host header merges into
     * the status icons and the bottom controls cover Back / Home / Recents.
     * Pad the root so those bars stay visible the same way they do on older versions.
     */
    public static void keepLiveContentClearOfSystemBars(@Nullable Activity activity) {
        if (!isEdgeToEdgeRequired() || activity == null) {
            return;
        }
        setupActivity(activity);
        showSystemBars(activity);
        applyRootContentInsets(activity);
    }

    /** Keeps the status bar and 3-button / gesture navigation bar on screen. */
    public static void showSystemBars(@Nullable Activity activity) {
        if (!isEdgeToEdgeRequired() || activity == null) {
            return;
        }
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                activity.getWindow(), activity.getWindow().getDecorView());
        if (controller == null) {
            return;
        }
        controller.show(WindowInsetsCompat.Type.statusBars()
                | WindowInsetsCompat.Type.navigationBars());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);
    }

    /**
     * Applies system bar insets to the activity's root content view.
     * Call after {@code setContentView} for activities that do not extend a base
     * activity with automatic inset handling.
     */
    public static void applyRootContentInsets(@Nullable Activity activity) {
        if (!isEdgeToEdgeRequired() || activity == null) {
            return;
        }

        View content = activity.findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            ViewGroup contentGroup = (ViewGroup) content;
            if (contentGroup.getChildCount() > 0) {
                applySystemBarInsets(contentGroup.getChildAt(0));
            }
        }
    }

    /**
     * Adds system bar inset padding to a root layout so the entire screen content
     * stays below the status bar and above the navigation bar.
     */
    public static void applySystemBarInsets(@Nullable View view) {
        if (!isEdgeToEdgeRequired() || view == null) {
            return;
        }

        final int initialPaddingLeft = view.getPaddingLeft();
        final int initialPaddingTop = view.getPaddingTop();
        final int initialPaddingRight = view.getPaddingRight();
        final int initialPaddingBottom = view.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomInset = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(
                    initialPaddingLeft + systemBars.left,
                    initialPaddingTop + systemBars.top,
                    initialPaddingRight + systemBars.right,
                    initialPaddingBottom + bottomInset
            );
            return new WindowInsetsCompat.Builder(windowInsets)
                    .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.NONE)
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.NONE)
                    .build();
        });
        ViewCompat.requestApplyInsets(view);
    }

    /**
     * Adds navigation-bar inset padding to a bottom bar so it sits above the
     * system navigation buttons without leaving a visible gap.
     */
    public static void applyBottomInset(View view) {
        if (!isEdgeToEdgeRequired() || view == null) {
            return;
        }

        final int initialPaddingBottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets navBars = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    initialPaddingBottom + navBars.bottom
            );
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    /**
     * Adds status-bar inset padding to a top header/toolbar.
     */
    public static void applyTopInset(@Nullable View view) {
        if (!isEdgeToEdgeRequired() || view == null) {
            return;
        }

        final int initialPaddingTop = view.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets statusBars = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    initialPaddingTop + statusBars.top,
                    v.getPaddingRight(),
                    v.getPaddingBottom()
            );
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    /**
     * Firebase UI Auth calls {@code setTheme()} after {@code super.onCreate()}, which is too
     * late for Android 15 edge-to-edge opt-out. Register this so phone/email screens keep the
     * action bar from covering the form.
     */
    public static void installFirebaseUiInsetFix(@Nullable Application application) {
        if (!isEdgeToEdgeRequired() || application == null) {
            return;
        }

        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPreCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                if (!isFirebaseUiVisibleActivity(activity)) {
                    return;
                }
                WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), true);
                activity.getWindow().setStatusBarColor(
                        ContextCompat.getColor(activity, R.color.colorPrimary));
                activity.getWindow().setNavigationBarColor(
                        ContextCompat.getColor(activity, R.color.colorWhite));
            }

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            }

            @Override
            public void onActivityPostCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                if (isFirebaseUiVisibleActivity(activity)) {
                    preventActionBarOverlap(activity);
                }
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
            }
        });
    }

    private static boolean isFirebaseUiVisibleActivity(@NonNull Activity activity) {
        String name = activity.getClass().getName();
        if (!name.startsWith(FIREBASE_UI_AUTH_PACKAGE)) {
            return false;
        }
        return !name.contains("KickoffActivity")
                && !name.contains("SingleSignInActivity")
                && !name.contains("CredentialSaveActivity")
                && !name.contains("EmailLinkCatcherActivity");
    }

    /**
     * If the phone form is still drawn under the action bar (OEM edge-to-edge quirks),
     * push content down by the overlap amount only.
     */
    private static void preventActionBarOverlap(@NonNull Activity activity) {
        final View content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }

        final int actionBarHeight = resolveActionBarSize(activity);
        final int initialPaddingLeft = content.getPaddingLeft();
        final int initialPaddingTop = content.getPaddingTop();
        final int initialPaddingRight = content.getPaddingRight();
        final int initialPaddingBottom = content.getPaddingBottom();

        content.post(() -> {
            WindowInsetsCompat rootInsets = ViewCompat.getRootWindowInsets(content);
            int statusBarHeight = 0;
            int navBarHeight = 0;
            if (rootInsets != null) {
                statusBarHeight = rootInsets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
                navBarHeight = rootInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                int imeHeight = rootInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
                navBarHeight = Math.max(navBarHeight, imeHeight);
            }

            int[] location = new int[2];
            content.getLocationOnScreen(location);
            int contentDrawnTop = location[1] + content.getPaddingTop();
            int expectedTop = statusBarHeight + actionBarHeight;
            int extraTop = Math.max(0, expectedTop - contentDrawnTop);
            // Only inset the bottom when the toolbar is still overlaying — otherwise the
            // window already fits system bars and extra padding would leave a gap.
            int extraBottom = extraTop > 0
                    ? Math.max(0, navBarHeight - content.getPaddingBottom())
                    : 0;

            if (extraTop == 0 && extraBottom == 0) {
                return;
            }

            content.setPadding(
                    initialPaddingLeft,
                    initialPaddingTop + extraTop,
                    initialPaddingRight,
                    initialPaddingBottom + extraBottom
            );
        });
    }

    private static int resolveActionBarSize(@NonNull Activity activity) {
        TypedValue typedValue = new TypedValue();
        if (activity.getTheme().resolveAttribute(androidx.appcompat.R.attr.actionBarSize, typedValue, true)) {
            return TypedValue.complexToDimensionPixelSize(
                    typedValue.data, activity.getResources().getDisplayMetrics());
        }
        return Math.round(56 * activity.getResources().getDisplayMetrics().density);
    }
}
