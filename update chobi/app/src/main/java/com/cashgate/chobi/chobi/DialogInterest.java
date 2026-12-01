package com.cashgate.chobi.chobi;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.OnOkClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.InterestResponse;
import com.cashgate.chobi.model.Request.InterestRequest;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textview.MaterialTextView;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class DialogInterest extends DialogFragment  {

    private static final String TAG = DialogInterest.class.getSimpleName();

    private FloatingActionButton fab_select;
    private MaterialTextView tv_skip;
    private AppCompatImageView btnBack;
    private RecyclerView interest_rec;
    private ProgressBar progressBar;
    private OnOkClickListener callBack;
    private Context context;
    private String from;
    private Point mDisplaySize = new Point();

    CategoryAdapter categoryAdapter;
    ArrayList<InterestResponse.Interest> categoryResponse = new ArrayList<>();
    ArrayList<InterestResponse.Interest> selectedInterestList = new ArrayList<>();
    ArrayList<String> profileInterestList = new ArrayList<>();

    private ApiInterface apiInterface;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialogInterface, int keyCode, KeyEvent keyEvent) {
                if (keyCode == KeyEvent.KEYCODE_BACK && keyEvent.getAction() == KeyEvent.ACTION_UP) {
                    // Your code here
                    dismiss();
                    return true; // Capture onKey
                }
                return false; // Don't capture
            }
        });
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.surface_color)));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            Window window = dialog.getWindow();
            WindowManager.LayoutParams wlp = window.getAttributes();
            wlp.gravity = Gravity.CENTER;
            window.setAttributes(wlp);
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CommonFun.INSTANCE.changesStatusBarColor(getActivity(),true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View itemView = inflater.inflate(R.layout.dialog_interest, container, false);
        return itemView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getDialog() != null && getDialog().getWindow() != null) {
            Window window = getDialog().getWindow();
            window.getWindowManager().getDefaultDisplay().getSize(mDisplaySize);
        }
        findViews(view);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        FlexboxLayoutManager flexboxLayoutManager = new FlexboxLayoutManager(context);
        flexboxLayoutManager.setFlexDirection(FlexDirection.ROW);
        flexboxLayoutManager.setJustifyContent(JustifyContent.FLEX_START);
        interest_rec.setLayoutManager(flexboxLayoutManager); // set LayoutManager to RecyclerView
        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
        if (from != null && from.equals(Constants.TAG_SIGNUP)) {
            btnBack.setVisibility(View.GONE);
        } else {
            btnBack.setVisibility(View.VISIBLE);
        }
        btnBack.setOnClickListener(v->{
            dismissAllowingStateLoss();
        });
        tv_skip.setOnClickListener(v->{
            selectedInterestList.clear();
//                categoryAdapter.notifyDataSetChanged();
            selectedInterestList.addAll(categoryResponse);
            if (categoryAdapter != null) {
                categoryAdapter.notifyDataSetChanged();
                if (selectedInterestList.size() > 0)
                    saveInterestToApi(selectedInterestList);
            }
        });

        fab_select.setOnClickListener(v->{
            Timber.d("onViewClicked: %s", App.getGsonPrettyInstance().toJson(selectedInterestList));
            if (selectedInterestList.size() > 0) {
                if (selectedInterestList.size() == 1 && selectedInterestList.get(0).getName().equals(Constants.TAG_MUTED)) {
                    Toasty.warning(context, R.string.interest_warning, Toasty.LENGTH_SHORT).show();
                } else {
                    ArrayList<InterestResponse.Interest> tempList = new ArrayList<>(selectedInterestList);
                    for (InterestResponse.Interest interest : selectedInterestList) {
                        if (interest.getName().equals(Constants.TAG_MUTED)) {
                            tempList.remove(interest);
                        }
                    }
                    saveInterestToApi(tempList);
                }
            } else {
                Toasty.warning(context, R.string.interest_warning, Toasty.LENGTH_SHORT).show();
            }
        });
        String interestList = SharedPref.getString(SharedPref.INTEREST_LIST, "");
        profileInterestList = new ArrayList<String>(Arrays.asList(interestList.split(",")));
        categoryAdapter = new CategoryAdapter(context, categoryResponse, mDisplaySize);
        interest_rec.setAdapter(categoryAdapter);
        categoryAdapter.notifyDataSetChanged();
        getInterestFromApi();
    }

    private void findViews(View itemView) {
        btnBack = itemView.findViewById(R.id.btnBack);
        tv_skip = itemView.findViewById(R.id.tv_skip);
        fab_select = itemView.findViewById(R.id.fab_select);
        interest_rec = itemView.findViewById(R.id.interest_rec);
        progressBar = itemView.findViewById(R.id.progressBar);
    }



    public void setContext(FragmentActivity activity) {
        this.context = activity;
    }

    public void setCallBack(OnOkClickListener onOkClickListener) {
        this.callBack = onOkClickListener;
    }

    private void getInterestFromApi() {
        if (NetworkReceiver.isConnected()) {
            fab_select.setEnabled(false);
            tv_skip.setEnabled(false);
            progressBar.setVisibility(View.VISIBLE);
            Call<InterestResponse> call = apiInterface.getInterestList();
            call.enqueue(new Callback<InterestResponse>() {
                @Override
                public void onResponse(@NotNull Call<InterestResponse> call, @NotNull Response<InterestResponse> response) {
                    try{
                        if (response.isSuccessful() && response.body().getStatus().equals("true")) {
//                        Timber.d("getInterestFromApi: %s", App.getGsonPrettyInstance().toJson(response.body().getInterests()));
                            categoryResponse.addAll(response.body().getInterests());
                            for (InterestResponse.Interest interest : categoryResponse) {
                                for (String interestName : profileInterestList) {
                                    if (interest.getName().equals(interestName)) {
                                        selectedInterestList.add(interest);
                                    }
                                }
                            }
                            //// crash log fixes
                        } else if (response.body().getStatus() != null && response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.Account_block));
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(context).clearDB();
                            Intent logout = new Intent(context, MainActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    /*if (response.isSuccessful() && response.body().getStatus().equals("true")) {
//                        Timber.d("getInterestFromApi: %s", App.getGsonPrettyInstance().toJson(response.body().getInterests()));
                        categoryResponse.addAll(response.body().getInterests());
                        for (InterestResponse.Interest interest : categoryResponse) {
                            for (String interestName : profileInterestList) {
                                if (interest.getName().equals(interestName)) {
                                    selectedInterestList.add(interest);
                                }
                            }
                        }
                        //// crash log fixes
                    } else if (response.body().getStatus() != null && response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                        App.makeToast(getString(R.string.Account_block));
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(context).clearDB();
                        Intent logout = new Intent(context, MainActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                    }*/
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            enableButtons(true);
                            progressBar.setVisibility(View.GONE);
                            categoryAdapter.notifyDataSetChanged();
                        }
                    });
                }

                @Override
                public void onFailure(Call<InterestResponse> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Timber.e("getInterestFromApi: %s", t.getMessage());
                    enableButtons(true);
                }
            });
        }
    }


    private void saveInterestToApi(ArrayList<InterestResponse.Interest> isSelectedInterest) {
        if (NetworkReceiver.isConnected()) {
            progressBar.setVisibility(View.VISIBLE);
            enableButtons(false);
            InterestRequest interestRequest = new InterestRequest();
            interestRequest.setUserId(GetSet.getUserId());
            interestRequest.setToken(GetSet.getAuthToken());
            JSONArray jsonArray = new JSONArray();
            for (InterestResponse.Interest interest : isSelectedInterest) {
                jsonArray.put(interest.getName());
            }
            interestRequest.setInterest(String.valueOf(jsonArray));

//        Timber.d("SaveInterest: %s ", App.getGsonPrettyInstance().toJson(interestRequest));

            Call<Map<String, String>> call = apiInterface.saveInterest(interestRequest);

            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    Map<String, String> body = response.body();
                    if (response.isSuccessful() && body != null
                            && Constants.TAG_TRUE.equals(body.get(Constants.TAG_STATUS))) {
                        StringBuilder sb = new StringBuilder();
                        for (InterestResponse.Interest interest : isSelectedInterest) {
                            sb.append(interest.getName()).append(",");
                        }
                        if (isSelectedInterest.size() > 0) {
                            String interest = sb.deleteCharAt(sb.length() - 1).toString();
                            SharedPref.putString(SharedPref.INTEREST_LIST, interest);
                        }
                        notifyInterestSaveFinished();
                    } else {
                        enableButtons(true);
                        progressBar.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    Timber.e("saveInterestToApi: %s", t.getMessage());
                    enableButtons(true);
                    progressBar.setVisibility(View.GONE);
                }
            });
        } else {
            enableButtons(true);
        }
    }

    private void enableButtons(boolean enabled) {
        fab_select.setEnabled(enabled);
        tv_skip.setEnabled(enabled);
        btnBack.setEnabled(enabled);
    }

    /**
     * Notifies the host after interests are saved. callBack may be null if the
     * fragment was recreated (e.g. config change) without restoring the listener.
     */
    private void notifyInterestSaveFinished() {
        progressBar.setVisibility(View.GONE);
        if (callBack == null) {
            dismissAllowingStateLoss();
            return;
        }
        if (from != null && from.equals(Constants.TAG_PROFILE)) {
            callBack.onOkClicked("", from);
        } else {
            callBack.onOkClicked("", "");
        }
    }

    public void setFrom(String from) {
        this.from = from;
    }


    public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

        Context mContext;
        ArrayList<InterestResponse.Interest> interestResponse;

        Point display;

        public CategoryAdapter(Context mContext, ArrayList<InterestResponse.Interest> InterestResponse,
                               final @NonNull Point display) {
            this.mContext = mContext;
            this.interestResponse = InterestResponse;
            this.display = display;
        }

        @NonNull
        @Override
        public CategoryAdapter.CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_interest_choose, parent, false);
            return new CategoryViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(@NonNull CategoryViewHolder holder, int pos) {
            int position = holder.getAbsoluteAdapterPosition();
            Timber.d("onBindViewHolder: %s", interestResponse.get(position).getName());
            if (interestResponse.get(position).getName().equals(Constants.TAG_MUTED)) {
                holder.itemView.setVisibility(View.GONE);
//                holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(0, 0));
                holder.parentLay.setVisibility(View.GONE);
            } else {
                holder.itemView.setVisibility(View.VISIBLE);
//                RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//                holder.itemView.setLayoutParams(params);
                holder.parentLay.setVisibility(View.VISIBLE);

               /* Glide.with(holder.mImageView)
                        .load(interestResponse.get(position).getIntIcon())
                        .error(R.mipmap.ic_launcher)
                        .into(holder.mImageView);*/

                holder.mTvTitle.setText(interestResponse.get(position).getName());

               /* FrameLayout.LayoutParams itemParams = (FrameLayout.LayoutParams) holder.parentLay.getLayoutParams();
                itemParams.height = imageHeight(mDisplaySize, position);
                holder.parentLay.setLayoutParams(itemParams);*/
                if (!selectedInterestList.contains(categoryResponse.get(position))) {
//                    holder.mCardView.setStrokeColor(getResources().getColor(R.color.colorWhite));
                    unselectTag(holder);
                } else {

                    selectTag(holder);

//                    holder.mCardView.setStrokeColor(getResources().getColor(R.color.colorPrimary));
                }

                holder.mCardView.setOnClickListener(v -> {
                    if (!selectedInterestList.contains(categoryResponse.get(position))) {
                        selectedInterestList.add(categoryResponse.get(position));
//                        holder.mCardView.setStrokeColor(getResources().getColor(R.color.colorPrimary));
                        selectTag(holder);
                    } else {
                        selectedInterestList.remove(categoryResponse.get(position));
//                        holder.mCardView.setStrokeColor(getResources().getColor(R.color.colorWhite));
                        unselectTag(holder);
                    }
                });
            }
        }

        private void selectTag(@NonNull CategoryViewHolder holder) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                holder.titleLay.setBackgroundColor(context.getColor(R.color.colorPrimary));
                holder.mTvTitle.setTextColor(context.getColor((R.color.colorWhite)));
            } else {
                holder.titleLay.setBackgroundColor(context.getResources().getColor(R.color.colorPrimary));
                holder.mTvTitle.setTextColor(context.getResources().getColor(R.color.colorWhite));
            }
        }

        private void unselectTag(@NonNull CategoryViewHolder holder) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                holder.titleLay.setBackgroundColor(context.getColor(R.color.surface_color));
                holder.mTvTitle.setTextColor(context.getColor((R.color.colorPrimary)));
            } else {
                holder.titleLay.setBackgroundColor(context.getResources().getColor(R.color.surface_color));
                holder.mTvTitle.setTextColor(context.getResources().getColor(R.color.colorPrimary));
            }
        }




        @Override
        public int getItemCount() {
            return interestResponse.size();
        }


        private int imageHeight(@NonNull Point display, int position) {

            int height1 = display.y / 100 * 30;
            int height2 = display.y / 100 * 25;
            if (position % 2 == 0) return height1;
            else return height2;
        }

        public class CategoryViewHolder extends RecyclerView.ViewHolder {

            TextView mTvTitle;
            ConstraintLayout titleLay;
            //            ImageView mImageView;
            RelativeLayout parentLay;
            MaterialCardView mCardView;

            public CategoryViewHolder(@NonNull View itemView) {
                super(itemView);

                mTvTitle = itemView.findViewById(R.id.mTvTitle);
                titleLay = itemView.findViewById(R.id.titleLay);
//                mImageView = itemView.findViewById(R.id.mImageView);
                parentLay = itemView.findViewById(R.id.parentLay);
                mCardView = itemView.findViewById(R.id.mCardView);
            }
        }

    }
}
