package com.cashgate.chobi.meishe;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.effect.SeekBarWithNumber;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayout;

import com.cashgate.chobi.model.GetFilterResponse;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.meishe.MeisheRemoteMakeupRegistry;

import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MeisheFilterBottomSheet extends BottomSheetDialogFragment {
    private static final String TAG = "MeisheFilterBottomSheet";
    private static final String ARG_INITIAL_TOP_TAB = "arg_initial_top_tab";
    public static final int TAB_FILTER = 0;
    public static final int TAB_MAKEUP = 1;
    public static final int TAB_BEAUTY = 2;
    public static final int TAB_BACKGROUND = 3;
    private static final String BACKGROUND_PREFIX = "meishebg:";
    private static final String CATEGORY_LIP = "Lip";
    private static final String CATEGORY_EYESHADOW = "Eyeshadow";
    private static final String CATEGORY_EYEBROW = "Eyebrow";
    private static final String CATEGORY_EYELASH = "Eyelash";
    private static final String CATEGORY_EYELINER = "Eyeliner";
    private static final String CATEGORY_BLUSHER = "Blusher";
    private static final String CATEGORY_BRIGHTEN = "Brighten";
    private static final String CATEGORY_SHADOW = "Shadow";
    private static final String CATEGORY_EYEBALL = "Eyeball";
    private static final String[] MAKEUP_CATEGORIES = {
            CATEGORY_LIP,
            CATEGORY_EYESHADOW,
            CATEGORY_EYEBROW,
            CATEGORY_EYELASH,
            CATEGORY_EYELINER,
            CATEGORY_BLUSHER,
            CATEGORY_BRIGHTEN,
            CATEGORY_SHADOW,
            CATEGORY_EYEBALL
    };

    public interface OnFilterSelectedListener {
        void onFilterSelected(String filterName); // null = None
    }

    private OnFilterSelectedListener listener;
    private int selectedPosition = 0;
    private final List<MeisheFilterCatalog.SheetRow> filterRows = new ArrayList<>();
    private final List<MeisheFilterCatalog.SheetRow> makeupRows = new ArrayList<>();
    private final List<MeisheFilterCatalog.SheetRow> backgroundRows = new ArrayList<>();
    private final List<MeisheFilterCatalog.SheetRow> rows = new ArrayList<>();
    private final Map<String, List<MeisheFilterCatalog.SheetRow>> makeupRowsByCategory = new LinkedHashMap<>();
    private final Map<String, List<MeisheFilterCatalog.SheetRow>> beautyRowsByCategory = new LinkedHashMap<>();
    private boolean makeupFromApi = false;
    private final Map<String, List<MeisheFilterCatalog.SheetRow>> filterRowsByCategory = new LinkedHashMap<>();
    private boolean showingMakeup = false;
    private String selectedMakeupCategory = CATEGORY_LIP;
    private String selectedBeautyCategory = "";
    private String selectedFilterCategory = "";
    private float currentMakeupIntensity = 1.0f;

    private FilterAdapter filterAdapter;
    private TabLayout filterMakeupTabLayout;
    private TabLayout categoryTabs;
    private TabLayout.OnTabSelectedListener categoryTabsListener;
    private ProgressBar loading;
    private int initialTopTab = TAB_FILTER;

    public static MeisheFilterBottomSheet newInstance() {
        return new MeisheFilterBottomSheet();
    }

    public static MeisheFilterBottomSheet newInstance(int initialTopTab) {
        MeisheFilterBottomSheet sheet = new MeisheFilterBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_INITIAL_TOP_TAB, initialTopTab);
        sheet.setArguments(args);
        return sheet;
    }

    public void setOnFilterSelectedListener(OnFilterSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottomsheet_meishe_filters, container, false);

        filterRows.clear();
        filterRows.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
        makeupRows.clear();
        // Default = packaged assets; will be replaced if API provides makeup list.
        makeupRows.addAll(MeisheMakeupCatalog.buildSheetRows(requireContext()));
        backgroundRows.clear();
        backgroundRows.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
        backgroundRows.add(new MeisheFilterCatalog.SheetRow("Green", BACKGROUND_PREFIX + "green", true, null, null, null));
        backgroundRows.add(new MeisheFilterCatalog.SheetRow("Blue", BACKGROUND_PREFIX + "blue", true, null, null, null));
        backgroundRows.add(new MeisheFilterCatalog.SheetRow("Red", BACKGROUND_PREFIX + "red", true, null, null, null));
        backgroundRows.add(new MeisheFilterCatalog.SheetRow("White", BACKGROUND_PREFIX + "white", true, null, null, null));
        backgroundRows.add(new MeisheFilterCatalog.SheetRow("Black", BACKGROUND_PREFIX + "black", true, null, null, null));
        prepareMakeupCategories();

        rows.clear();
        rows.addAll(filterRows);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerFilters);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        filterAdapter = new FilterAdapter();
        recyclerView.setAdapter(filterAdapter);

        SeekBar seekBar = view.findViewById(R.id.seekBarMakeupIntensity);
        filterMakeupTabLayout = view.findViewById(R.id.filter_makeup_tab_layout);
        categoryTabs = view.findViewById(R.id.makeup_category_tab_layout);
        loading = view.findViewById(R.id.loadingFilters);

        //  Setup seekbar
        setupMakeupSeekBar(seekBar);
        enforceSingleLineTopTabs();

        // Category tabs are reused:
        // - Filter tab: API categories like Mood, ...
        // - Makeup tab: static makeup categories
        setupCategoryTabsForCurrentTopTab(filterAdapter);

        if (filterMakeupTabLayout != null) {
            Bundle args = getArguments();
            if (args != null) {
                initialTopTab = args.getInt(ARG_INITIAL_TOP_TAB, TAB_FILTER);
            }
            filterMakeupTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    int position = tab != null ? tab.getPosition() : 0;
                    showingMakeup = position == 1;
                    boolean showingBeauty = position == 2;
                    boolean showingBackground = position == 3;
                    rows.clear();
                    if (showingMakeup) {
                        setupCategoryTabsForCurrentTopTab(filterAdapter);
                        // Show seekbar only on Makeup tab
                        if (seekBar != null) {
                            seekBar.setVisibility(View.VISIBLE);
                        }
                        rows.addAll(rowsForSelectedCategory());
                    } else if (showingBeauty) {
                        setupCategoryTabsForCurrentTopTab(filterAdapter);
                        if (seekBar != null) {
                            seekBar.setVisibility(View.VISIBLE);
                        }
                        rows.addAll(rowsForSelectedBeautyCategory());
                    } else if (showingBackground) {
                        if (categoryTabs != null) categoryTabs.setVisibility(View.GONE);
                        //  Hide seekbar on Background tab
                        if (seekBar != null) {
                            seekBar.setVisibility(View.GONE);
                        }
                        rows.addAll(backgroundRows);
                    } else {
                        setupCategoryTabsForCurrentTopTab(filterAdapter);
                        //  Hide seekbar on Filter tab
                        if (seekBar != null) {
                            seekBar.setVisibility(View.GONE);
                        }
                        rows.addAll(rowsForSelectedFilterCategory());
                    }
                    selectedPosition = 0;
                    filterAdapter.notifyDataSetChanged();
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });

            if (initialTopTab < TAB_FILTER || initialTopTab > TAB_BACKGROUND) {
                initialTopTab = TAB_FILTER;
            }
            TabLayout.Tab initialTab = filterMakeupTabLayout.getTabAt(initialTopTab);
            if (initialTab != null) {
                initialTab.select();
            }
        }

        showLoading(true);
        fetchFiltersFromApi();

        return view;
    }

    private void showLoading(boolean show) {
        if (loading == null) return;
        loading.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void enforceSingleLineTopTabs() {
        if (filterMakeupTabLayout == null) return;
        filterMakeupTabLayout.post(() -> {
            // Force uppercase via TabLayout API (more reliable than TextView all-caps on some devices).
            for (int i = 0; i < filterMakeupTabLayout.getTabCount(); i++) {
                TabLayout.Tab tab = filterMakeupTabLayout.getTabAt(i);
                if (tab != null && tab.getText() != null) {
                    tab.setText(tab.getText().toString().toUpperCase(Locale.ROOT));
                }
            }
            ViewGroup strip = (ViewGroup) filterMakeupTabLayout.getChildAt(0);
            if (strip == null) return;
            for (int i = 0; i < strip.getChildCount(); i++) {
                View tabView = strip.getChildAt(i);
                if (!(tabView instanceof ViewGroup)) continue;
                ViewGroup tabGroup = (ViewGroup) tabView;
                for (int j = 0; j < tabGroup.getChildCount(); j++) {
                    View child = tabGroup.getChildAt(j);
                    if (child instanceof TextView) {
                        TextView tv = (TextView) child;
                        tv.setSingleLine(true);
                        tv.setMaxLines(1);
                        tv.setEllipsize(TextUtils.TruncateAt.END);
                    }
                }
            }
        });
    }

    private void fetchFiltersFromApi() {
        if (!isAdded() || getContext() == null) {
            showLoading(false);
            return;
        }
        ApiInterface api = ApiClient.INSTANCE.getClient(requireContext()).create(ApiInterface.class);
        api.GetFiltersApi().enqueue(new Callback<GetFilterResponse>() {
            @Override
            public void onResponse(@NonNull Call<GetFilterResponse> call,
                                   @NonNull Response<GetFilterResponse> response) {
                if (!isAdded() || getContext() == null || filterAdapter == null) {
                    showLoading(false);
                    return;
                }
                showLoading(false);
                GetFilterResponse body = response.body();
                boolean ok = body != null && "true".equalsIgnoreCase(body.getStatus());

                // Cache model bundle URLs for MeisheEffectsHelper (download happens lazily).
                if (ok && body != null) {
                    MeisheRemoteModelBundle.setFromApi(body.getModels());
                }

                MeisheRemoteFilterRegistry.clear();
                MeisheRemoteMakeupRegistry.clear();
                filterRows.clear();
                filterRows.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
                filterRowsByCategory.clear();
                makeupRowsByCategory.clear();
                beautyRowsByCategory.clear();
                makeupFromApi = false;

                if (ok && body.getResult() != null) {
                    for (GetFilterResponse.ResultBlock block : body.getResult()) {
                        if (block == null || block.getFilters() == null) continue;
                        for (GetFilterResponse.FilterGroup group : block.getFilters()) {
                            if (group == null || group.getResult() == null) continue;
                            String title = group.getTitle() != null ? group.getTitle().trim() : "";
                            if (title.isEmpty()) title = "Filters";

                            List<MeisheFilterCatalog.SheetRow> list = filterRowsByCategory.get(title);
                            if (list == null) {
                                list = new ArrayList<>();
                                list.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
                                filterRowsByCategory.put(title, list);
                            }

                            for (GetFilterResponse.FilterItem item : group.getResult()) {
                                if (item == null) continue;
                                String key = MeisheRemoteFilterRegistry.keyFor(item);
                                if (key == null || key.isEmpty()) continue;
                                MeisheRemoteFilterRegistry.register(item);

                                String label = item.getName() != null && !item.getName().isEmpty()
                                        ? item.getName()
                                        : key;
                                String thumbUrl = MeisheRemoteFilterDownloader.toAbsoluteUrl(item.getImage_path());
                                list.add(new MeisheFilterCatalog.SheetRow(
                                        label,
                                        "meisheremote:" + key,
                                        true,
                                        null,
                                        null,
                                        thumbUrl
                                ));
                            }
                        }
                    }

                    // Makeup groups (dynamic categories)
                    for (GetFilterResponse.ResultBlock block : body.getResult()) {
                        if (block == null || block.getMakeup() == null) continue;
                        for (GetFilterResponse.MakeupGroup group : block.getMakeup()) {
                            if (group == null || group.getResult() == null) continue;
                            String title = group.getTitle() != null ? group.getTitle().trim() : "";
                            if (title.isEmpty()) title = "Makeup";

                            List<MeisheFilterCatalog.SheetRow> list = makeupRowsByCategory.get(title);
                            if (list == null) {
                                list = new ArrayList<>();
                                list.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
                                makeupRowsByCategory.put(title, list);
                            }
                            for (GetFilterResponse.FilterItem item : group.getResult()) {
                                if (item == null) continue;
                                final boolean isRealMakeupPack = isApiMakeupPack(item);
                                String key = isRealMakeupPack
                                        ? MeisheRemoteMakeupRegistry.keyFor(item)
                                        : MeisheRemoteFilterRegistry.keyFor(item);
                                if (key == null || key.isEmpty()) continue;
                                if (isRealMakeupPack) {
                                    MeisheRemoteMakeupRegistry.register(item);
                                } else {
                                    // Beauty rows can be served under "makeup" group but actually are VIDEOFX packs.
                                    MeisheRemoteFilterRegistry.register(item);
                                }
                                String label = item.getName() != null && !item.getName().isEmpty() ? item.getName() : key;
                                String thumbUrl = MeisheRemoteFilterDownloader.toAbsoluteUrl(item.getImage_path());
                                list.add(new MeisheFilterCatalog.SheetRow(
                                        label,
                                        isRealMakeupPack
                                                ? "meishemakeupremote:" + key
                                                : "meisheremote:" + key,
                                        true,
                                        null,
                                        null,
                                        thumbUrl
                                ));
                                Log.d(TAG, "API group=" + title
                                        + " item=" + label
                                        + " mappedValue="
                                        + (isRealMakeupPack ? "meishemakeupremote:" + key : "meisheremote:" + key));
                            }
                        }
                    }
                    makeupFromApi = !makeupRowsByCategory.isEmpty();

                    // Beauty groups (Facetype / MicroShape / ...)
                    for (GetFilterResponse.ResultBlock block : body.getResult()) {
                        if (block == null || block.getBeauty() == null) continue;
                        for (GetFilterResponse.BeautyGroup group : block.getBeauty()) {
                            if (group == null || group.getResult() == null) continue;
                            String title = group.getTitle() != null ? group.getTitle().trim() : "";
                            if (title.isEmpty()) title = "Beauty";

                            List<MeisheFilterCatalog.SheetRow> list = beautyRowsByCategory.get(title);
                            if (list == null) {
                                list = new ArrayList<>();
                                list.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
                                beautyRowsByCategory.put(title, list);
                            }

                            for (GetFilterResponse.FilterItem item : group.getResult()) {
                                if (item == null) continue;
                                String key = MeisheRemoteFilterRegistry.keyFor(item);
                                if (key == null || key.isEmpty()) continue;
                                MeisheRemoteFilterRegistry.register(item);

                                String label = item.getName() != null && !item.getName().isEmpty()
                                        ? item.getName()
                                        : key;
                                String thumbUrl = MeisheRemoteFilterDownloader.toAbsoluteUrl(item.getImage_path());
                                list.add(new MeisheFilterCatalog.SheetRow(
                                        label,
                                        "meisheremote:" + key,
                                        true,
                                        null,
                                        null,
                                        thumbUrl
                                ));
                            }
                        }
                    }
                }

                // Default selected filter category (first from API) and flatten into filterRows for legacy fallback.
                if (selectedFilterCategory.isEmpty() && !filterRowsByCategory.isEmpty()) {
                    selectedFilterCategory = filterRowsByCategory.keySet().iterator().next();
                }
                filterRows.clear();
                filterRows.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
                for (List<MeisheFilterCatalog.SheetRow> catList : filterRowsByCategory.values()) {
                    if (catList == null) continue;
                    for (int i = 0; i < catList.size(); i++) {
                        // skip the per-category "None"
                        if (i == 0) continue;
                        filterRows.add(catList.get(i));
                    }
                }

                if (filterRowsByCategory.isEmpty() && filterRows.size() <= 1) {
                    List<MeisheFilterCatalog.SheetRow> fallback =
                            MeisheFilterCatalog.buildSheetRows(requireContext());
                    for (int i = 1; i < fallback.size(); i++) {
                        filterRows.add(fallback.get(i));
                    }
                }

                int tabPos = filterMakeupTabLayout != null ? filterMakeupTabLayout.getSelectedTabPosition() : 0;
                if (tabPos == 0) {
                    rows.clear();
                    setupCategoryTabsForCurrentTopTab(filterAdapter);
                    rows.addAll(rowsForSelectedFilterCategory());
                    selectedPosition = 0;
                }
                // If currently on Makeup tab, refresh its list from API too.
                if (tabPos == 1) {
                    setupCategoryTabsForCurrentTopTab(filterAdapter);
                    rows.clear();
                    rows.addAll(rowsForSelectedCategory());
                    selectedPosition = 0;
                }
                if (tabPos == 2) {
                    setupCategoryTabsForCurrentTopTab(filterAdapter);
                    rows.clear();
                    rows.addAll(rowsForSelectedBeautyCategory());
                    selectedPosition = 0;
                }
                filterAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<GetFilterResponse> call, @NonNull Throwable t) {
                if (!isAdded() || getContext() == null || filterAdapter == null) {
                    showLoading(false);
                    return;
                }
                showLoading(false);
                MeisheRemoteFilterRegistry.clear();
                MeisheRemoteMakeupRegistry.clear();
                filterRows.clear();
                filterRows.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
                filterRowsByCategory.clear();
                beautyRowsByCategory.clear();
                List<MeisheFilterCatalog.SheetRow> fallback =
                        MeisheFilterCatalog.buildSheetRows(requireContext());
                for (int i = 1; i < fallback.size(); i++) {
                    filterRows.add(fallback.get(i));
                }
                int tabPos = filterMakeupTabLayout != null ? filterMakeupTabLayout.getSelectedTabPosition() : 0;
                if (tabPos == 0) {
                    rows.clear();
                    rows.addAll(filterRows);
                    selectedPosition = 0;
                }
                filterAdapter.notifyDataSetChanged();
            }
        });
    }

    private static boolean isApiMakeupPack(@NonNull GetFilterResponse.FilterItem item) {
        return hasValue(item.getMakeup_path())
                || hasValue(item.getMakeup_json_path())
                || hasValue(item.getExtra_json_path());
    }

    private static boolean hasValue(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private void setupCategoryTabsForCurrentTopTab(FilterAdapter adapter) {
        if (categoryTabs == null || adapter == null) return;

        if (categoryTabsListener != null) {
            categoryTabs.removeOnTabSelectedListener(categoryTabsListener);
            categoryTabsListener = null;
        }
        categoryTabs.removeAllTabs();

        int top = filterMakeupTabLayout != null ? filterMakeupTabLayout.getSelectedTabPosition() : 0;
        if (top == 1) {
            // Makeup categories (prefer API groups if present)
            if (makeupFromApi && !makeupRowsByCategory.isEmpty()) {
                for (String title : makeupRowsByCategory.keySet()) {
                    categoryTabs.addTab(categoryTabs.newTab().setText(title));
                }
                if (selectedMakeupCategory == null || selectedMakeupCategory.isEmpty()) {
                    selectedMakeupCategory = makeupRowsByCategory.keySet().iterator().next();
                }
                int index = 0;
                int i = 0;
                for (String title : makeupRowsByCategory.keySet()) {
                    if (title.equals(selectedMakeupCategory)) { index = i; break; }
                    i++;
                }
                TabLayout.Tab initial = categoryTabs.getTabAt(index);
                if (initial != null) initial.select();

                categoryTabsListener = new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        if (tab == null || tab.getText() == null) return;
                        selectedMakeupCategory = tab.getText().toString();
                        if (!showingMakeup) return;
                        rows.clear();
                        rows.addAll(rowsForSelectedCategory());
                        selectedPosition = 0;
                        adapter.notifyDataSetChanged();
                    }

                    @Override public void onTabUnselected(TabLayout.Tab tab) {}
                    @Override public void onTabReselected(TabLayout.Tab tab) {}
                };
                categoryTabs.addOnTabSelectedListener(categoryTabsListener);
                categoryTabs.setVisibility(View.VISIBLE);
                return;
            }

            // Fallback to packaged makeup categories
            for (String category : MAKEUP_CATEGORIES) {
                categoryTabs.addTab(categoryTabs.newTab().setText(category));
            }
            int index = 0;
            for (int i2 = 0; i2 < MAKEUP_CATEGORIES.length; i2++) {
                if (MAKEUP_CATEGORIES[i2].equals(selectedMakeupCategory)) {
                    index = i2;
                    break;
                }
            }
            TabLayout.Tab initial = categoryTabs.getTabAt(index);
            if (initial != null) initial.select();

            categoryTabsListener = new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab == null || tab.getText() == null) return;
                    selectedMakeupCategory = tab.getText().toString();
                    if (!showingMakeup) return;
                    rows.clear();
                    rows.addAll(rowsForSelectedCategory());
                    selectedPosition = 0;
                    adapter.notifyDataSetChanged();
                }

                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            };
            categoryTabs.addOnTabSelectedListener(categoryTabsListener);
            categoryTabs.setVisibility(View.VISIBLE);
            return;
        }

        if (top == 2) {
            if (!beautyRowsByCategory.isEmpty()) {
                for (String title : beautyRowsByCategory.keySet()) {
                    categoryTabs.addTab(categoryTabs.newTab().setText(title));
                }
                if (selectedBeautyCategory == null || selectedBeautyCategory.isEmpty()) {
                    selectedBeautyCategory = beautyRowsByCategory.keySet().iterator().next();
                }
                int index = 0;
                int i = 0;
                for (String title : beautyRowsByCategory.keySet()) {
                    if (title.equals(selectedBeautyCategory)) {
                        index = i;
                        break;
                    }
                    i++;
                }
                TabLayout.Tab initial = categoryTabs.getTabAt(index);
                if (initial != null) initial.select();

                categoryTabsListener = new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        if (tab == null || tab.getText() == null) return;
                        selectedBeautyCategory = tab.getText().toString();
                        if (filterMakeupTabLayout != null && filterMakeupTabLayout.getSelectedTabPosition() != 2) {
                            return;
                        }
                        rows.clear();
                        rows.addAll(rowsForSelectedBeautyCategory());
                        selectedPosition = 0;
                        adapter.notifyDataSetChanged();
                    }

                    @Override public void onTabUnselected(TabLayout.Tab tab) {}
                    @Override public void onTabReselected(TabLayout.Tab tab) {}
                };
                categoryTabs.addOnTabSelectedListener(categoryTabsListener);
                categoryTabs.setVisibility(View.VISIBLE);
                return;
            }
            categoryTabs.setVisibility(View.GONE);
            return;
        }

        if (top == 0 && !filterRowsByCategory.isEmpty()) {
            // Filter categories from API: Mood, ...
            for (String title : filterRowsByCategory.keySet()) {
                categoryTabs.addTab(categoryTabs.newTab().setText(title));
            }
            int index = 0;
            int i = 0;
            for (String title : filterRowsByCategory.keySet()) {
                if (title.equals(selectedFilterCategory)) {
                    index = i;
                    break;
                }
                i++;
            }
            TabLayout.Tab initial = categoryTabs.getTabAt(index);
            if (initial != null) initial.select();

            categoryTabsListener = new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab == null || tab.getText() == null) return;
                    selectedFilterCategory = tab.getText().toString();
                    if (filterMakeupTabLayout != null && filterMakeupTabLayout.getSelectedTabPosition() != 0) {
                        return;
                    }
                    rows.clear();
                    rows.addAll(rowsForSelectedFilterCategory());
                    selectedPosition = 0;
                    adapter.notifyDataSetChanged();
                }

                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            };
            categoryTabs.addOnTabSelectedListener(categoryTabsListener);
            categoryTabs.setVisibility(View.VISIBLE);
            return;
        }

        categoryTabs.setVisibility(View.GONE);
    }

    private List<MeisheFilterCatalog.SheetRow> rowsForSelectedFilterCategory() {
        if (selectedFilterCategory != null && !selectedFilterCategory.isEmpty()) {
            List<MeisheFilterCatalog.SheetRow> list = filterRowsByCategory.get(selectedFilterCategory);
            if (list != null && !list.isEmpty()) return list;
        }
        if (!filterRowsByCategory.isEmpty()) {
            return filterRowsByCategory.values().iterator().next();
        }
        return filterRows;
    }

    private List<MeisheFilterCatalog.SheetRow> rowsForSelectedBeautyCategory() {
        if (selectedBeautyCategory != null && !selectedBeautyCategory.isEmpty()) {
            List<MeisheFilterCatalog.SheetRow> list = beautyRowsByCategory.get(selectedBeautyCategory);
            if (list != null && !list.isEmpty()) return list;
        }
        if (!beautyRowsByCategory.isEmpty()) {
            return beautyRowsByCategory.values().iterator().next();
        }
        List<MeisheFilterCatalog.SheetRow> noneOnly = new ArrayList<>();
        noneOnly.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
        return noneOnly;
    }

    // ✅ New method — clean seekbar setup
    // Update method signature and body
    private void setupMakeupSeekBar(SeekBar seekBar) {
        if (seekBar == null) return;

        seekBar.setVisibility(View.GONE);
        seekBar.setMax(100);
        seekBar.setProgress(100); // full by default

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (!fromUser) return;
                currentMakeupIntensity = progress / 100f;
                MeisheEffectsHelper.getInstance().setMakeupIntensityPublic(currentMakeupIntensity);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                currentMakeupIntensity = sb.getProgress() / 100f;
                MeisheEffectsHelper.getInstance().setMakeupIntensityPublic(currentMakeupIntensity);
            }
        });
    }

    private void prepareMakeupCategories() {
        makeupRowsByCategory.clear();
        for (String category : MAKEUP_CATEGORIES) {
            List<MeisheFilterCatalog.SheetRow> list = new ArrayList<>();
            list.add(new MeisheFilterCatalog.SheetRow("None", null, false, null, null, null));
            makeupRowsByCategory.put(category, list);
        }
        for (MeisheFilterCatalog.SheetRow row : makeupRows) {
            if (row == null || row.value == null) {
                continue;
            }
            String cat = inferMakeupCategory(row);
            List<MeisheFilterCatalog.SheetRow> list = makeupRowsByCategory.get(cat);
            if (list == null) {
                list = makeupRowsByCategory.get(CATEGORY_LIP);
            }
            if (list != null) {
                list.add(row);
            }
        }
    }

    private void setupMakeupCategoryTabs(TabLayout tabs, FilterAdapter adapter) {
        if (tabs == null) {
            return;
        }
        tabs.removeAllTabs();
        for (String category : MAKEUP_CATEGORIES) {
            tabs.addTab(tabs.newTab().setText(category));
        }
        int index = 0;
        for (int i = 0; i < MAKEUP_CATEGORIES.length; i++) {
            if (MAKEUP_CATEGORIES[i].equals(selectedMakeupCategory)) {
                index = i;
                break;
            }
        }
        TabLayout.Tab initial = tabs.getTabAt(index);
        if (initial != null) {
            initial.select();
        }
        tabs.setVisibility(showingMakeup ? View.VISIBLE : View.GONE);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab == null || tab.getText() == null) {
                    return;
                }
                selectedMakeupCategory = tab.getText().toString();
                if (!showingMakeup) {
                    return;
                }
                rows.clear();
                rows.addAll(rowsForSelectedCategory());
                selectedPosition = 0;
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private List<MeisheFilterCatalog.SheetRow> rowsForSelectedCategory() {
        if (makeupFromApi && !makeupRowsByCategory.isEmpty()) {
            List<MeisheFilterCatalog.SheetRow> list = makeupRowsByCategory.get(selectedMakeupCategory);
            if (list != null) return list;
            return makeupRowsByCategory.values().iterator().next();
        }
        List<MeisheFilterCatalog.SheetRow> list = makeupRowsByCategory.get(selectedMakeupCategory);
        if (list == null) list = makeupRowsByCategory.get(CATEGORY_LIP);
        return list != null ? list : new ArrayList<>();
    }

    private String inferMakeupCategory(MeisheFilterCatalog.SheetRow row) {
        String byInfo = readMakeupIdFromInfo(row.value);
        if (!byInfo.isEmpty()) {
            String mapped = normalizeMakeupCategory(byInfo);
            if (!mapped.isEmpty()) {
                return mapped;
            }
        }
        String text = (row.label == null ? "" : row.label) + " " + (row.value == null ? "" : row.value);
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("eyeshadow"))
            return CATEGORY_EYESHADOW;
        if (lower.contains("eyebrow"))
            return CATEGORY_EYEBROW;
        if (lower.contains("eyelash"))
            return CATEGORY_EYELASH;
        if (lower.contains("eyeliner"))
            return CATEGORY_EYELINER;
        if (lower.contains("blusher") || lower.contains("blush"))
            return CATEGORY_BLUSHER;
        if (lower.contains("brighten"))
            return CATEGORY_BRIGHTEN;
        if (lower.contains("shadow"))
            return CATEGORY_SHADOW;
        if (lower.contains("eyeball") || lower.contains("coloredcontact") || lower.contains("contact"))
            return CATEGORY_EYEBALL;
        return CATEGORY_LIP;
    }

    private String readMakeupIdFromInfo(String value) {
        if (value == null || !value.startsWith("meishemakeup:") || getContext() == null) {
            return "";
        }
        String folder = value.substring("meishemakeup:".length());
        String resolved = MeisheMakeupCatalog.resolveCanonicalAssetFolder(requireContext(), folder);
        try (InputStream in = requireContext().getAssets().open(resolved + "/info.json")) {
            byte[] bytes = new byte[4096];
            StringBuilder sb = new StringBuilder();
            int n;
            while ((n = in.read(bytes)) > 0) {
                sb.append(new String(bytes, 0, n));
            }
            JSONObject o = new JSONObject(sb.toString());
            return o.optString("makeupId", "");
        } catch (Exception ignored) {
            return "";
        }
    }

    private String normalizeMakeupCategory(String raw) {
        if (raw == null) {
            return "";
        }
        String v = raw.trim().toLowerCase(Locale.ROOT);
        if (v.equals("lip"))
            return CATEGORY_LIP;
        if (v.equals("eyeshadow"))
            return CATEGORY_EYESHADOW;
        if (v.equals("eyebrow"))
            return CATEGORY_EYEBROW;
        if (v.equals("eyelash"))
            return CATEGORY_EYELASH;
        if (v.equals("eyeliner"))
            return CATEGORY_EYELINER;
        if (v.equals("blusher"))
            return CATEGORY_BLUSHER;
        if (v.equals("brighten"))
            return CATEGORY_BRIGHTEN;
        if (v.equals("shadow"))
            return CATEGORY_SHADOW;
        if (v.equals("coloredcontact") || v.equals("eyeball"))
            return CATEGORY_EYEBALL;
        return "";
    }

    class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.FilterVH> {

        @NonNull
        @Override
        public FilterVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View item = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_meishe_filter, parent, false);
            return new FilterVH(item);
        }

        @Override
        public void onBindViewHolder(@NonNull FilterVH holder, int position) {
            MeisheFilterCatalog.SheetRow row = rows.get(position);
            holder.previewBindSeq++;
            final int seq = holder.previewBindSeq;
            holder.lottie.setFailureListener(null);

            holder.tvName.setText(row.label);
            // holder.itemView.setAlpha(position == selectedPosition ? 1.0f : 0.5f);

            holder.lottie.cancelAnimation();
            holder.lottie.clearAnimation();
            Glide.with(holder.itemView.getContext()).clear(holder.ivPreview);
            // RecyclerView cell reuse fix: clear any solid color left by Background tab items.
            holder.ivPreview.setBackgroundColor(android.graphics.Color.TRANSPARENT);

            if (row.remoteCoverUrl != null && !row.remoteCoverUrl.isEmpty()) {
                holder.lottie.setVisibility(View.GONE);
                holder.ivPreview.setVisibility(View.VISIBLE);
                holder.ivPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Glide.with(holder.itemView.getContext())
                        .load(row.remoteCoverUrl)
                        .centerCrop()
                        .error(R.drawable.none)
                        .into(holder.ivPreview);
            } else if (!row.packaged) {
                holder.lottie.setVisibility(View.GONE);
                holder.ivPreview.setVisibility(View.VISIBLE);
                holder.ivPreview.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                holder.ivPreview.setImageResource(R.drawable.none);
            } else if (row.lottieAssetPath != null) {
                holder.ivPreview.setVisibility(View.INVISIBLE);
                holder.lottie.setVisibility(View.VISIBLE);
                holder.lottie.setFailureListener(t -> {
                    if (holder.previewBindSeq != seq)
                        return;
                    applyCoverOnly(holder, row, seq);
                });
                holder.lottie.setAnimation(row.lottieAssetPath);
                holder.lottie.playAnimation();
            } else {
                if (row.value != null && row.value.startsWith(BACKGROUND_PREFIX)) {
                    holder.lottie.setVisibility(View.GONE);
                    holder.ivPreview.setVisibility(View.VISIBLE);
                    holder.ivPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    // Background segmentation should be a flat fill.
                    // Use a color swatch instead of any sample image.
                    holder.ivPreview.setImageDrawable(null);
                    String key = row.value.substring(BACKGROUND_PREFIX.length()).trim().toLowerCase(Locale.US);
                    int colorInt;
                    if ("blue".equals(key)) {
                        colorInt = android.graphics.Color.BLUE;
                    } else if ("red".equals(key)) {
                        colorInt = android.graphics.Color.RED;
                    } else if ("white".equals(key)) {
                        colorInt = android.graphics.Color.WHITE;
                    } else if ("black".equals(key)) {
                        colorInt = android.graphics.Color.BLACK;
                    } else {
                        // green default
                        colorInt = ContextCompat.getColor(holder.itemView.getContext(), R.color.color_green);
                    }
                    holder.ivPreview.setBackgroundColor(colorInt);
                } else {
                    applyCoverOnly(holder, row, seq);
                }
            }

            holder.itemView.setOnClickListener(v -> {
                selectedPosition = position;
                notifyDataSetChanged();
                String value = row.value;
                if (listener != null) {
                    listener.onFilterSelected(value);
                }
                // Fix: makeup sometimes appears late on the video view after selection.
                // Prime the AR makeup path a few times after selecting a makeup package so the
                // updated texture becomes visible immediately across devices.
                try {
                    final boolean isMakeup = value != null
                            && (value.startsWith("meishemakeup:")
                            || value.startsWith("meishemakeupremote:"));
                    if (isMakeup) {
                        Handler h = new Handler(Looper.getMainLooper());
                        h.post(() -> MeisheEffectsHelper.getInstance().pokeMakeupPrimeAfterCameraStarted());
                        h.postDelayed(() -> MeisheEffectsHelper.getInstance().pokeMakeupPrimeAfterCameraStarted(), 120L);
                        h.postDelayed(() -> MeisheEffectsHelper.getInstance().pokeMakeupPrimeAfterCameraStarted(), 350L);
                        h.postDelayed(() -> MeisheEffectsHelper.getInstance().pokeMakeupPrimeAfterCameraStarted(), 700L);
                    }
                } catch (Throwable ignored) {
                }
                // Keep bottom sheet open after selection.
            });
        }

        private void applyCoverOnly(@NonNull FilterVH holder, MeisheFilterCatalog.SheetRow row, int seq) {
            if (holder.previewBindSeq != seq)
                return;
            holder.lottie.cancelAnimation();
            holder.lottie.clearAnimation();
            holder.lottie.setVisibility(View.GONE);
            if (row.coverAssetPath != null && !row.coverAssetPath.isEmpty()) {
                holder.ivPreview.setVisibility(View.VISIBLE);
                holder.ivPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                // Encode path segments so dots/special chars in folder names load reliably from
                // assets.
                Uri uri = Uri.parse("file:///android_asset/" + row.coverAssetPath);
                Glide.with(holder.itemView.getContext())
                        .load(uri)
                        .centerCrop()
                        .error(R.drawable.none)
                        .into(holder.ivPreview);
            } else {
                holder.ivPreview.setVisibility(View.VISIBLE);
                holder.ivPreview.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                holder.ivPreview.setImageResource(R.drawable.none);
            }
        }

        @Override
        public void onViewRecycled(@NonNull FilterVH holder) {
            holder.previewBindSeq++;
            holder.lottie.setFailureListener(null);
            holder.lottie.cancelAnimation();
            holder.lottie.clearAnimation();
            Glide.with(holder.itemView.getContext()).clear(holder.ivPreview);
            holder.ivPreview.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        class FilterVH extends RecyclerView.ViewHolder {
            final TextView tvName;
            final ImageView ivPreview;
            final LottieAnimationView lottie;
            int previewBindSeq;

            FilterVH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvFilterName);
                ivPreview = v.findViewById(R.id.ivFilterPreview);
                lottie = v.findViewById(R.id.lottieFilterPreview);
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();

        if (getDialog() instanceof com.google.android.material.bottomsheet.BottomSheetDialog) {
            com.google.android.material.bottomsheet.BottomSheetDialog dialog = (com.google.android.material.bottomsheet.BottomSheetDialog) getDialog();

            View bottomSheet = dialog.findViewById(
                    com.google.android.material.R.id.design_bottom_sheet);

            if (bottomSheet != null) {
                bottomSheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            }
        }
    }
}
