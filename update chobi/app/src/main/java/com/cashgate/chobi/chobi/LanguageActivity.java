package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.model.LanguageData;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LanguageActivity extends BaseFragmentActivity {


    private static final String TAG = LanguageActivity.class.getSimpleName();
    private RecyclerView recyclerView;
    private TextView txtTitle;
    private ImageView btnBack;
    //  private LinearLayout progressLay;
    // private ProgressBar progressBar;
    private String[] resourceArray;
    List<LanguageData> languageList = new ArrayList<>();
    LanguageAdapter languageAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        recyclerView = findViewById(R.id.recyclerView);
        txtTitle = findViewById(R.id.txtTitle);
        btnBack = findViewById(R.id.btnBack);
        //  progressLay = findViewById(R.id.progressLay);
        //  progressBar = findViewById(R.id.progressBar);
        hideLoading();
        resourceArray = getResources().getStringArray(R.array.language_array);
        Log.d(TAG, "onCreate_resourceArray: " + new Gson().toJson(resourceArray));
        List<String> tempList = Arrays.asList(resourceArray);
        for (String list : tempList) {
            String lang[] = list.split("-");
            String langTitle = lang[0];
            String langCode = lang[1];
            LanguageData data = new LanguageData();
            data.language = langTitle;
            data.languageCode = langCode;
            languageList.add(data);
        }

        txtTitle.setText(R.string.language);
        final LinearLayoutManager layoutManager = new LinearLayoutManager(LanguageActivity.this);
        recyclerView.setLayoutManager(layoutManager);
        languageAdapter = new LanguageAdapter(this, languageList);
        recyclerView.setAdapter(languageAdapter);

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });

        LocaleManager.getLanguageName(this);

    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    private void showLoading() {
        //  progressBar.setIndeterminate(true);
        //  progressLay.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        //   progressBar.setIndeterminate(false);
        //  progressLay.setVisibility(View.GONE);
    }

    public class LanguageAdapter extends RecyclerView.Adapter {
        /*List<String> helpTitleLists;*/
        Context context;
        List<LanguageData> languageList = new ArrayList<>();
        private RecyclerView.ViewHolder viewHolder;

       /* public LanguageAdapter(Context context, List<String> helpTitleLists) {
            this.helpTitleLists = helpTitleLists;
            this.context = context;

        }*/

        public LanguageAdapter(Context context, List<LanguageData> languageList) {
            this.languageList = languageList;
            this.context = context;

        }

        @Override
        public RecyclerView.@NotNull ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.item_language, parent, false);
            viewHolder = new MyViewHolder(itemView);
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            final LanguageData data = languageList.get(position);

            ((MyViewHolder) holder).langTitle.setText(data.language);
            if (data.languageCode.equals(LocaleManager.getLanguageCode(context))) {
                ((MyViewHolder) holder).tick.setChecked(true);
            } else {
                ((MyViewHolder) holder).tick.setChecked(false);
            }

            ((MyViewHolder) holder).mainLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setNewLocale(context, data.languageCode, data.language);
                }
            });

            ((MyViewHolder) holder).tick.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.i(TAG, "langonBindViewHoldersmai: " + data.language + "Code" + data.languageCode);
                    setNewLocale(context, data.languageCode, data.language);
                }
            });

        }

        private void setTranslateLanguage(String languageCode) {
            languageAdapter.notifyDataSetChanged();
            SharedPref.putString(SharedPref.CHAT_LANGUAGE, languageCode);
            Intent data = new Intent();
            data.putExtra("languagecode", languageCode);
            setResult(RESULT_OK, data);
            finish();
        }

        private void setNewLocale(Context context, String languageCode, String languageName) {
            languageAdapter.notifyDataSetChanged();
            SharedPref.putString(Constants.TAG_LANGUAGE_CODE, languageCode);
            LocaleManager.setNewLocale(context, languageCode, languageName);
            Log.i(TAG, "setNewLocale: " + languageCode + "" + languageName);
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }

        @Override
        public int getItemCount() {
            return languageList.size();
        }

        @SuppressLint("NonConstantResourceId")
        public class MyViewHolder extends RecyclerView.ViewHolder {

            MaterialRadioButton tick;
            RelativeLayout mainLay;
            TextView langTitle;

            public MyViewHolder(View view) {
                super(view);
                tick = view.findViewById(R.id.tick_radio);
                mainLay = view.findViewById(R.id.mainLay);
                langTitle = view.findViewById(R.id.helpTitle);
            }

        }
    }
}
