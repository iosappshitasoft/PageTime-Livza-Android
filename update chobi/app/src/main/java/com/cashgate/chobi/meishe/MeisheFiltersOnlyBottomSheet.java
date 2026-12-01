package com.cashgate.chobi.meishe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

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

import android.net.Uri;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Filters-only variant of {@link MeisheFilterBottomSheet}.
 *
 * Shows only the "Filters" list (packaged + API remote filters).
 * Does not include Makeup or Background UI.
 */
public class MeisheFiltersOnlyBottomSheet extends BottomSheetDialogFragment {

    public interface OnFilterSelectedListener {
        void onFilterSelected(@Nullable String filterName); // null = None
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

    public static MeisheFiltersOnlyBottomSheet newInstance() {
        return new MeisheFiltersOnlyBottomSheet();
    }

    public void setOnFilterSelectedListener(@Nullable OnFilterSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottomsheet_meishe_filters, container, false);

        // Hide elements we don't use in the "filters only" sheet.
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
                rows.clear();
                rows.addAll(rowsForSelectedFilterCategory());
                selectedPosition = 0;
                if (filterAdapter != null) {
                    filterAdapter.notifyDataSetChanged();
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        };
        categoryTabs.addOnTabSelectedListener(categoryTabsListener);
        categoryTabs.setVisibility(View.VISIBLE);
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

    private final class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_meishe_filter, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            MeisheFilterCatalog.SheetRow row = rows.get(position);
            holder.previewBindSeq++;
            final int seq = holder.previewBindSeq;
            holder.tvName.setText(row.label);
            holder.lottie.setFailureListener(null);
            holder.lottie.cancelAnimation();
            holder.lottie.clearAnimation();
            Glide.with(holder.itemView.getContext()).clear(holder.ivPreview);

            // Preview: remote URL > lottie (if present) > asset cover > placeholder.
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
            } else if (row.lottieAssetPath != null && !row.lottieAssetPath.isEmpty()) {
                holder.ivPreview.setVisibility(View.INVISIBLE);
                holder.lottie.setVisibility(View.VISIBLE);
                holder.lottie.setFailureListener(t -> {
                    if (holder.previewBindSeq != seq) return;
                    applyCoverOnly(holder, row, seq);
                });
                holder.lottie.setAnimation(row.lottieAssetPath);
                holder.lottie.playAnimation();
            } else {
                applyCoverOnly(holder, row, seq);
            }

            holder.itemView.setOnClickListener(v -> {
                selectedPosition = position;
                notifyDataSetChanged();
                if (listener != null) {
                    listener.onFilterSelected(row != null ? row.value : null);
                }
                dismissAllowingStateLoss();
            });
        }

        private void applyCoverOnly(@NonNull VH holder, MeisheFilterCatalog.SheetRow row, int seq) {
            if (holder.previewBindSeq != seq) return;
            holder.lottie.cancelAnimation();
            holder.lottie.clearAnimation();
            holder.lottie.setVisibility(View.GONE);
            if (row.coverAssetPath != null && !row.coverAssetPath.isEmpty()) {
                holder.ivPreview.setVisibility(View.VISIBLE);
                holder.ivPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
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
        public void onViewRecycled(@NonNull VH holder) {
            holder.previewBindSeq++;
            holder.lottie.setFailureListener(null);
            holder.lottie.cancelAnimation();
            holder.lottie.clearAnimation();
            Glide.with(holder.itemView.getContext()).clear(holder.ivPreview);
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        final class VH extends RecyclerView.ViewHolder {
            final TextView tvName;
            final ImageView ivPreview;
            final LottieAnimationView lottie;
            int previewBindSeq;
            VH(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvFilterName);
                ivPreview = itemView.findViewById(R.id.ivFilterPreview);
                lottie = itemView.findViewById(R.id.lottieFilterPreview);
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

