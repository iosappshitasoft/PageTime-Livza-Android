package com.app.pagetime.pagetime.home;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.app.pagetime.R;
import com.app.pagetime.external.CrystalRangeSeekbar;
import com.app.pagetime.external.OnRangeSeekbarChangeListener;
import com.app.pagetime.external.OnRangeSeekbarFinalValueListener;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.callback.OnOkCancelClickListener;
import com.app.pagetime.pagetime.MainActivity;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.DialogBuyGems;
import com.app.pagetime.pagetime.GemsStoreActivity;
import com.app.pagetime.pagetime.LocationFilterActivity;
import com.app.pagetime.pagetime.PrimeActivity;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.event.FilterEvent;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private static final String TAG = HomeFragment.class.getSimpleName();
    private ApiInterface apiInterface;
    private Context context;
    private LinearLayout tabLayout;
    private Button btnRecent, btnFollowings;
    private ViewPager viewPager;
    private ImageView btnFilter, btnSearch, btnLocation;
    private Dialog dialog;
    private LinearLayout filterLay;
    private RelativeLayout locationLay;
    private CrystalRangeSeekbar seekBar;
    private ImageView btnApply, btnCancel;
    private RadioButton btnGirls, btnGuys, btnBoth;
    private TextView txtAge, txtLocation, labelLocation;

    public static final int BOTTOM_MARGIN = 150;
    private boolean isFilterApplied = false, isAllLocationSelected = true, isLoading = true;
    private String genderSelected = Constants.TAG_BOTH;
    private int minimumAge = Constants.MIN_AGE;
    private int maximumAge = Constants.MAX_AGE;
    private ArrayList<String> filterLocations = new ArrayList<>();
    private ArrayList<String> tempLocations = new ArrayList<>();
    private Long selectedPosition;
    AppUtils appUtils;
    private int previousPosition = 0;

    @Override
    public void onStart() {
        super.onStart();
    }

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_home, container, false);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        initView(rootView);
        appUtils = new AppUtils(getActivity());
        return rootView;
    }

    private void initView(View rootView) {
        tabLayout = rootView.findViewById(R.id.tabLayout);
        btnRecent = rootView.findViewById(R.id.btnRecent);
        btnFollowings = rootView.findViewById(R.id.btnFollowings);
        viewPager = rootView.findViewById(R.id.viewPager);
        btnFilter = rootView.findViewById(R.id.btnFilter);
        btnSearch = rootView.findViewById(R.id.btnSearch);
        tempLocations = AdminData.locationList != null
                ? new ArrayList<>(AdminData.locationList) : new ArrayList<>();
        initFilterDialog(getActivity(), 0, 0);

        if (btnSearch != null) {
            btnSearch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).openSearch();
                    }
                }
            });
        }

        btnRecent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewPager.setCurrentItem(0);
            }
        });

        btnFollowings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewPager.setCurrentItem(1);
            }
        });

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showFilterDialog(getActivity());
            }
        });

        viewPager.setOffscreenPageLimit(1);

        HomePagerAdapter pagerAdapter = new HomePagerAdapter(getChildFragmentManager());
        viewPager.setAdapter(pagerAdapter);
        viewPager.setCurrentItem(0);

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                if (previousPosition == 0) {
                    if (positionOffset > 5.0) {
                        btnFollowings.setTextColor(context.getResources().getColor(R.color.colorPrimaryText));
                        btnRecent.setTextColor(context.getResources().getColor(R.color.colorSecondaryText));
                    } else {
                        btnRecent.setTextColor(context.getResources().getColor(R.color.colorPrimaryText));
                        btnFollowings.setTextColor(context.getResources().getColor(R.color.colorSecondaryText));
                    }
                } else {
                    if (positionOffset > 5.0) {
                        btnRecent.setTextColor(context.getResources().getColor(R.color.colorPrimaryText));
                        btnFollowings.setTextColor(context.getResources().getColor(R.color.colorSecondaryText));
                    } else {
                        btnFollowings.setTextColor(context.getResources().getColor(R.color.colorPrimaryText));
                        btnRecent.setTextColor(context.getResources().getColor(R.color.colorSecondaryText));
                    }
                }
            }

            @Override
            public void onPageSelected(int position) {
                previousPosition = position;
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    public class HomePagerAdapter extends FragmentPagerAdapter {
        private int NUM_PAGES = 2;

        public HomePagerAdapter(FragmentManager fm) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                default: {
                    Bundle bundle = new Bundle();
                    bundle.putBoolean(Constants.TAG_FILTER_APPLIED, isFilterApplied);
                    bundle.putBoolean(Constants.TAG_LOCATION_SELECTED, isAllLocationSelected);
                    bundle.putString(Constants.TAG_GENDER, genderSelected);
                    bundle.putInt(Constants.TAG_MIN_AGE, seekBar.getSelectedMinValue().intValue());
                    bundle.putInt(Constants.TAG_MAX_AGE, seekBar.getSelectedMaxValue().intValue());
                    bundle.putStringArrayList(Constants.TAG_LOCATION, filterLocations);
                    return RecentFragment.newInstance(bundle);
                }
                case 1: {
                    Bundle bundle = new Bundle();
                    bundle.putBoolean(Constants.TAG_FILTER_APPLIED, isFilterApplied);
                    bundle.putBoolean(Constants.TAG_LOCATION_SELECTED, isAllLocationSelected);
                    bundle.putString(Constants.TAG_GENDER, genderSelected);
                    bundle.putInt(Constants.TAG_MIN_AGE, seekBar.getSelectedMinValue().intValue());
                    bundle.putInt(Constants.TAG_MAX_AGE, seekBar.getSelectedMaxValue().intValue());
                    bundle.putStringArrayList(Constants.TAG_LOCATION, filterLocations);
                    return FollowingsFragment.newInstance(bundle);
                }
            }
        }

        @Override
        public int getCount() {
            return NUM_PAGES;
        }
    }

    public View getTabView(int position, Context context) {
        // Given you have a custom layout in `res/layout/custom_tab.xml` with a TextView and ImageView
        View v = LayoutInflater.from(context).inflate(R.layout.layout_tab, null);
        TextView tabName = (TextView) v.findViewById(R.id.tabName);
        tabName.setText(getTabTitle(position));
        // ImageView indication = (ImageView) v.findViewById(R.id.indication);
        return v;
    }

    private String getTabTitle(int position) {
        if (position == 0) {
            return getString(R.string.recent);
        } else {
            return getString(R.string.followings);
        }
    }

    private void initFilterDialog(Context context, int x, int y) {
        // x -->  X-Cordinate
        // y -->  Y-Cordinate
        dialog = new Dialog(context, R.style.CustomDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_filter_top);
        dialog.setCanceledOnTouchOutside(true);

        filterLay = dialog.findViewById(R.id.filterLay);
        btnApply = dialog.findViewById(R.id.btnApply);
        btnCancel = dialog.findViewById(R.id.btnCancel);
        btnGirls = dialog.findViewById(R.id.btnGirls);
        btnGuys = dialog.findViewById(R.id.btnGuys);
        btnBoth = dialog.findViewById(R.id.btnBoth);
        txtAge = dialog.findViewById(R.id.txtAge);
        txtLocation = dialog.findViewById(R.id.txtLocation);
        btnLocation = dialog.findViewById(R.id.btnLocation);
        labelLocation = dialog.findViewById(R.id.labelLocation);
        seekBar = dialog.findViewById(R.id.seekBar);
        locationLay = dialog.findViewById(R.id.locationLay);


        if (LocaleManager.isRTL()) {
            btnLocation.setRotation(180);
        } else {
            btnLocation.setRotation(0);
        }

        initSeekBar();

        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                isAllLocationSelected = txtLocation.getText().toString().equalsIgnoreCase(getString(R.string.world_wide));
                filterLocations = new ArrayList<>();
                for (String location : tempLocations) {
                    filterLocations.add(location.trim());
                }
                if (btnGirls.isChecked()) genderSelected = Constants.TAG_FEMALE;
                else if (btnGuys.isChecked()) genderSelected = Constants.TAG_MALE;
                else if (btnBoth.isChecked()) genderSelected = Constants.TAG_BOTH;
                minimumAge = seekBar.getSelectedMinValue().intValue();
                maximumAge = seekBar.getSelectedMaxValue().intValue();
                isFilterApplied = !AppUtils.isDefaultDiscoveryFilter(
                        genderSelected, minimumAge, maximumAge, isAllLocationSelected);
                GetSet.setFilterApplied(isFilterApplied);
                GetSet.setFilterGender(genderSelected);
                GetSet.setFilterMinAge(String.valueOf(minimumAge));
                GetSet.setFilterMaxAge(String.valueOf(maximumAge));
                GetSet.setLocationApplied(!isAllLocationSelected);

                Bundle bundle = new Bundle();
                bundle.putBoolean(Constants.TAG_FILTER_APPLIED, isFilterApplied);
                bundle.putBoolean(Constants.TAG_LOCATION_SELECTED, isAllLocationSelected);
                bundle.putString(Constants.TAG_GENDER, genderSelected);
                bundle.putInt(Constants.TAG_MIN_AGE, seekBar.getSelectedMinValue().intValue());
                bundle.putInt(Constants.TAG_MAX_AGE, seekBar.getSelectedMaxValue().intValue());
                bundle.putStringArrayList(Constants.TAG_LOCATION, filterLocations);
                EventBus.getDefault().post(new FilterEvent(bundle));
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetFilters();
                dialog.dismiss();
                GetSet.setFilterApplied(false);
                GetSet.setFilterGender(Constants.TAG_BOTH);
                GetSet.setFilterMinAge(String.valueOf(Constants.MIN_AGE));
                GetSet.setFilterMaxAge(String.valueOf(Constants.MAX_AGE));
                GetSet.setLocationApplied(false);
                EventBus.getDefault().post(new FilterEvent(null));
            }
        });

        locationLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent locationIntent = new Intent(getActivity(), LocationFilterActivity.class);
                locationIntent.putExtra(Constants.TAG_FROM, Constants.TAG_HOME);
                locationIntent.putExtra(Constants.TAG_LOCATION_SELECTED, isAllLocationSelected);
                if (isAllLocationSelected) {
                    locationIntent.putStringArrayListExtra(Constants.TAG_FILTER_LOCATION, (ArrayList<String>) AdminData.locationList);
                } else {
                    locationIntent.putStringArrayListExtra(Constants.TAG_FILTER_LOCATION, tempLocations);
                }
                startActivityForResult(locationIntent, Constants.LOCATION_FILTER_REQUEST_CODE);
            }
        });

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        Window window = dialog.getWindow();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        lp.copyFrom(window.getAttributes());
        //This makes the dialog take up the full width
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.TOP;
        lp.x = x;
        lp.y = y;
        window.setAttributes(lp);
    }

    private void resetFilters() {
        genderSelected = Constants.TAG_BOTH;
        isFilterApplied = false;
        minimumAge = Constants.MIN_AGE;
        maximumAge = Constants.MAX_AGE;
        isAllLocationSelected = true;
        filterLocations = new ArrayList<>();
        tempLocations = AdminData.locationList != null
                ? new ArrayList<>(AdminData.locationList) : new ArrayList<>();
        txtLocation.setText(getString(R.string.world_wide));
        btnBoth.setChecked(true);
        btnGirls.setChecked(false);
        btnGuys.setChecked(false);
        resetSeekBar();
    }

    public void showFilterDialog(Context context) {
        if (!AdminData.hasLocationFilterData()) {
            tempLocations = new ArrayList<>();
        } else if (tempLocations == null || tempLocations.isEmpty()) {
            tempLocations = new ArrayList<>(AdminData.locationList);
        }
        if (dialog != null && !dialog.isShowing())
            dialog.show();
    }

    private void initSeekBar() {
        if (seekBar != null) {
            seekBar.setMinValue(Constants.MIN_AGE);
            seekBar.setMaxValue(Constants.MAX_AGE);
            seekBar.setMinStartValue(Constants.MIN_AGE);
            seekBar.setMaxStartValue(Constants.MAX_AGE);
            seekBar.apply();

            seekBar.setOnRangeSeekbarFinalValueListener(new OnRangeSeekbarFinalValueListener() {
                @Override
                public void finalValue(Number minValue, Number maxValue) {
                    if (NetworkReceiver.isConnected()) {
                        applyAge(minValue, maxValue);
                    } else {
                        App.makeToast(getString(R.string.no_internet_connection));
                        resetSeekBar();
                    }
                }
            });

            seekBar.setOnRangeSeekbarChangeListener(new OnRangeSeekbarChangeListener() {
                @Override
                public void valueChanged(Number minValue, Number maxValue) {
                    txtAge.setText(minValue + " - " + maxValue);
                }
            });
        }
    }

    void applyAge(Number minValue, Number maxValue) {
        minimumAge = minValue.intValue();
        maximumAge = maxValue.intValue();
        txtAge.setText(minValue + " - " + maxValue);
    }

    private void resetSeekBar() {
        seekBar.setMinValue(Constants.MIN_AGE);
        seekBar.setMaxValue(Constants.MAX_AGE);
        seekBar.setMinStartValue(Constants.MIN_AGE);
        seekBar.setMaxStartValue(Constants.MAX_AGE);
        seekBar.apply();
        txtAge.setText(Constants.MIN_AGE + " - " + Constants.MAX_AGE);
    }

    private void showGemsErrorDialog() {
        DialogBuyGems dialogBuyGems = new DialogBuyGems();
        dialogBuyGems.setContext(context);
        dialogBuyGems.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                startActivity(new Intent(context, GemsStoreActivity.class));
                dialogBuyGems.dismiss();
            }

            @Override
            public void onCancelClicked(Object o) {
                dialogBuyGems.dismiss();
            }
        });
        dialogBuyGems.show(getActivity().getSupportFragmentManager(), TAG);
    }

    private void goToPrime() {
        Intent prime = new Intent(getActivity(), PrimeActivity.class);
        prime.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(prime);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.LOCATION_FILTER_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (data != null && data.hasExtra(Constants.TAG_FILTER_LOCATION)) {
                isAllLocationSelected = data.getBooleanExtra(Constants.TAG_LOCATION_SELECTED, true);
                tempLocations = (ArrayList<String>) data.getSerializableExtra(Constants.TAG_FILTER_LOCATION);
                if (tempLocations.contains(getString(R.string.select_all))) {
                    txtLocation.setText(getString(R.string.world_wide));
                } else {
                    txtLocation.setText(TextUtils.join(",", tempLocations));
                }
            }
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    /*@Subscribe(threadMode = ThreadMode.MAIN)
    public void onNewStreamEvent(NewStreamEvent event) {
        updateIndication(1, event.hasNewStreams());
    }*/

    /*private void updateIndication(int position, boolean hasNewStreams) {
        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = tabLayout.getTabAt(i);
            View selected = tab.getCustomView();
            ImageView indication = selected.findViewById(R.id.indication);
            if (i == position && hasNewStreams) {
                indication.setVisibility(View.VISIBLE);
            } else {
                indication.setVisibility(View.GONE);
            }
        }
    }*/

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
