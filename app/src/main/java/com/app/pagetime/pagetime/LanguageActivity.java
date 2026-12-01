package com.app.pagetime.pagetime;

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
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.model.LanguageData;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class LanguageActivity extends BaseFragmentActivity {


    private static final String TAG = LanguageActivity.class.getSimpleName();
    RecyclerView recyclerView;
    TextView txtTitle;
    ImageView btnBack;
    List<String> langAry = new ArrayList<>();
    LanguageAdapter languageAdapter;
    ApiInterface apiInterface;
    List<LanguageData> languageList = new ArrayList<>();
    private String[] resourceArray;
    private String from;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
        txtTitle = (TextView) findViewById(R.id.txtTitle);
        btnBack = (ImageView) findViewById(R.id.btnBack);


        if (getIntent().hasExtra(Constants.TAG_FROM)) {
            from = getIntent().getStringExtra(Constants.TAG_FROM);
        }

        populateLanguageList();

        txtTitle.setText(R.string.language);

        final LinearLayoutManager layoutManager = new LinearLayoutManager(LanguageActivity.this);
        recyclerView.setLayoutManager(layoutManager);

        languageAdapter = new LanguageAdapter(LanguageActivity.this, languageList);
        recyclerView.setAdapter(languageAdapter);

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        LocaleManager.getLanguageName(this);


    }

    private void populateLanguageList() {
        languageList.clear();
        resourceArray = getResources().getStringArray(R.array.language_array);
        List<String> tempList = Arrays.asList(resourceArray);
        for (String list : tempList) {
            String[] lang = list.split("-");
            LanguageData data = new LanguageData();
            data.language = lang[0];
            data.languageCode = lang[1];
            languageList.add(data);
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    public class LanguageAdapter extends RecyclerView.Adapter {
        List<LanguageData> languageList = new ArrayList<>();
        Context context;
        private RecyclerView.ViewHolder viewHolder;

        public LanguageAdapter(Context context, List<LanguageData> languageList) {
            this.languageList = languageList;
            this.context = context;

        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
                ((MyViewHolder) holder).tick.setVisibility(View.VISIBLE);
            } else {
                ((MyViewHolder) holder).tick.setVisibility(View.GONE);
            }

            ((MyViewHolder) holder).mainLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyLanguage(data.languageCode, data.language);
                }
            });

        }

        private void applyLanguage(String languageCode, String languageName) {
            if (languageCode.equals(LocaleManager.getLanguageCode(context))) {
                finish();
                return;
            }
            languageAdapter.notifyDataSetChanged();
            SharedPref.putString(SharedPref.CHAT_LANGUAGE, languageCode);
            LocaleManager.setNewLocale(context, languageCode, languageName);
            Log.i(TAG, "applyLanguage: " + languageCode + " " + languageName);
            LocaleManager.restartApp(LanguageActivity.this);
        }

        @Override
        public int getItemCount() {
            return languageList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {

            @BindView(R.id.tick)
            ImageView tick;
            @BindView(R.id.mainLay)
            RelativeLayout mainLay;
            @BindView(R.id.helpTitle)
            TextView langTitle;


            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);

            }

        }
    }
}
