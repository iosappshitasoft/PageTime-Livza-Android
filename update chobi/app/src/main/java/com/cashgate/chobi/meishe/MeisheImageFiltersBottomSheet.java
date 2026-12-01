package com.cashgate.chobi.meishe;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import com.cashgate.chobi.model.GetFilterResponse;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Filters-only bottom sheet for still-image editing flows.
 *
 * Do NOT modify {@link MeisheFiltersOnlyBottomSheet}. This is a separate sheet used by
 * ImageAndAudioMixerActivity to apply Meishe VIDEOFX to images.
 */
public class MeisheImageFiltersBottomSheet extends BottomSheetDialogFragment {

    public interface OnFilterSelectedListener {
        void onFilterSelected(@Nullable String filterName); // null/"None" = reset
    }

    private OnFilterSelectedListener listener;
    private int selectedPosition = 0;

    private final List<MeisheFilterCatalog.SheetRow> filterRows = new ArrayList<>();
    private final Map<String, List<MeisheFilterCatalog.SheetRow>> filterRowsByCategory = new LinkedHashMap<>();
    private final List<MeisheFilterCatalog.SheetRow> rows = new ArrayList<>();

    private String selectedFilterCategory = "";
    private FilterAdapter filterAdapter;
    private TabLayout categoryTabs;
    private TabLayout.OnTabSelectedListener categoryTabsListener;
    private ProgressBar loading;

    public static MeisheImageFiltersBottomSheet newInstance() {
        return new MeisheImageFiltersBottomSheet();
    }

    @Override
    public int getTheme() {
        // Force transparent bottom-sheet background (prevents white corner artifacts on some activities/themes).
        return R.style.DialogKeyBoardStyle;
    }

    public void setOnFilterSelectedListener(@Nullable OnFilterSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottomsheet_meishe_filters, container, false);

        View topTabs = view.findViewById(R.id.filter_makeup_tab_layout);
        if (topTabs != null) topTabs.setVisibility(View.GONE);
        View seek = view.findViewById(R.id.seekBarMakeupIntensity);
        if (seek != null) seek.setVisibility(View.GONE);

        loading = view.findViewById(R.id.loadingFilters);
        categoryTabs = view.findViewById(R.id.makeup_category_tab_layout);
        if (categoryTabs != null) categoryTabs.setVisibility(View.GONE);

        filterRows.clear();
        filterRows.addAll(MeisheFilterCatalog.buildSheetRows(requireContext()));

        rows.clear();
        rows.addAll(filterRows);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerFilters);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        filterAdapter = new FilterAdapter();
        recyclerView.setAdapter(filterAdapter);

        setupCategoryTabsForFiltersOnly();

        showLoading(true);
        fetchFiltersFromApi();

        return view;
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
            try {
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void showLoading(boolean show) {
        if (loading == null) return;
        loading.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void fetchFiltersFromApi() {
        if (!isAdded() || getContext() == null) {
            showLoading(false);
            return;
        }
        ApiInterface api = ApiClient.INSTANCE.getClient(requireContext()).create(ApiInterface.class);
        api.GetFiltersApi().enqueue(new retrofit2.Callback<GetFilterResponse>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<GetFilterResponse> call,
                                   @NonNull retrofit2.Response<GetFilterResponse> response) {
                if (!isAdded() || getContext() == null || filterAdapter == null) {
                    showLoading(false);
                    return;
                }
                showLoading(false);

                GetFilterResponse body = response.body();
                boolean ok = body != null && "true".equalsIgnoreCase(body.getStatus());

                MeisheRemoteFilterRegistry.clear();
                filterRowsByCategory.clear();

                if (ok && body != null && body.getResult() != null) {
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
                }

                if ((selectedFilterCategory == null || selectedFilterCategory.isEmpty()) && !filterRowsByCategory.isEmpty()) {
                    selectedFilterCategory = filterRowsByCategory.keySet().iterator().next();
                }

                if (!filterRowsByCategory.isEmpty()) {
                    setupCategoryTabsForFiltersOnly();
                    rows.clear();
                    rows.addAll(rowsForSelectedFilterCategory());
                    selectedPosition = 0;
                    filterAdapter.notifyDataSetChanged();
                    return;
                }

                rows.clear();
                rows.addAll(filterRows);
                selectedPosition = 0;
                if (categoryTabs != null) categoryTabs.setVisibility(View.GONE);
                filterAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<GetFilterResponse> call, @NonNull Throwable t) {
                if (!isAdded() || getContext() == null || filterAdapter == null) {
                    showLoading(false);
                    return;
                }
                showLoading(false);
                MeisheRemoteFilterRegistry.clear();
                filterRowsByCategory.clear();

                rows.clear();
                rows.addAll(filterRows);
                selectedPosition = 0;
                if (categoryTabs != null) categoryTabs.setVisibility(View.GONE);
                filterAdapter.notifyDataSetChanged();
            }
        });
    }

    private void setupCategoryTabsForFiltersOnly() {
        if (categoryTabs == null) return;

        if (categoryTabsListener != null) {
            categoryTabs.removeOnTabSelectedListener(categoryTabsListener);
            categoryTabsListener = null;
        }
        categoryTabs.removeAllTabs();

        if (filterRowsByCategory.isEmpty()) {
            categoryTabs.setVisibility(View.GONE);
            return;
        }

        for (String title : filterRowsByCategory.keySet()) {
            categoryTabs.addTab(categoryTabs.newTab().setText(title));
        }
        categoryTabs.setVisibility(View.VISIBLE);

        int idx = 0;
        if (selectedFilterCategory != null && !selectedFilterCategory.isEmpty()) {
            int i = 0;
            for (String key : filterRowsByCategory.keySet()) {
                if (selectedFilterCategory.equals(key)) {
                    idx = i;
                    break;
                }
                i++;
            }
        }
        if (idx >= 0 && idx < categoryTabs.getTabCount()) {
            TabLayout.Tab t = categoryTabs.getTabAt(idx);
            if (t != null) t.select();
        }

        categoryTabsListener = new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab == null) return;
                selectedFilterCategory = String.valueOf(tab.getText());
                rows.clear();
                rows.addAll(rowsForSelectedFilterCategory());
                selectedPosition = 0;
                if (filterAdapter != null) filterAdapter.notifyDataSetChanged();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        };
        categoryTabs.addOnTabSelectedListener(categoryTabsListener);
    }

    private List<MeisheFilterCatalog.SheetRow> rowsForSelectedFilterCategory() {
        if (selectedFilterCategory == null || selectedFilterCategory.isEmpty()) {
            if (!filterRowsByCategory.isEmpty()) {
                selectedFilterCategory = filterRowsByCategory.keySet().iterator().next();
            } else {
                return filterRows;
            }
        }
        List<MeisheFilterCatalog.SheetRow> list = filterRowsByCategory.get(selectedFilterCategory);
        return list != null ? list : filterRows;
    }

    private final class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.Holder> {

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_meishe_filter, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            MeisheFilterCatalog.SheetRow row = rows.get(position);
            holder.name.setText(row.label != null ? row.label : "");

            if (row.remoteCoverUrl != null && !row.remoteCoverUrl.isEmpty()) {
                Glide.with(holder.thumb.getContext())
                        .load(row.remoteCoverUrl)
                        .placeholder(R.drawable.none)
                        .into(holder.thumb);
            } else if (row.coverAssetPath != null && !row.coverAssetPath.isEmpty()) {
                try {
                    holder.thumb.setImageURI(Uri.parse("file:///android_asset/" + row.coverAssetPath));
                } catch (Throwable ignored) {
                    holder.thumb.setImageResource(R.drawable.none);
                }
            } else {
                holder.thumb.setImageResource(R.drawable.none);
            }

            holder.itemView.setOnClickListener(v -> {
                selectedPosition = holder.getBindingAdapterPosition();
                if (selectedPosition < 0 || selectedPosition >= rows.size()) return;
                MeisheFilterCatalog.SheetRow picked = rows.get(selectedPosition);
                String value = picked.value;
                if (listener != null) {
                    listener.onFilterSelected(value);
                }
                notifyDataSetChanged();
            });
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        final class Holder extends RecyclerView.ViewHolder {
            final ImageView thumb;
            final TextView name;

            Holder(@NonNull View itemView) {
                super(itemView);
                thumb = itemView.findViewById(R.id.ivFilterPreview);
                name = itemView.findViewById(R.id.tvFilterName);
            }
        }
    }


}

