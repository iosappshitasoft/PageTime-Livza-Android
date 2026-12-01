package com.cashgate.chobi.Zego.pkbattle.fragments;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.activity.LeaderBoardActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.databinding.ActivityLeaderBoardBinding;
import com.cashgate.chobi.databinding.FeedbackDialogFragmentBinding;
import com.google.gson.Gson;

import im.zego.zim.ZIM;
import im.zego.zim.callback.ZIMLogUploadedCallback;
import im.zego.zim.entity.ZIMError;

public class FeedbackDialogFragment extends DialogFragment {

    private static final String TAG = "FeedbackDialogFragment";

    public static FeedbackDialogFragment dialog;

    FeedbackDialogFragmentBinding bind;
    Context context;

    public static FeedbackDialogFragment getInstance(FragmentManager fragmentManager,Context context){
        if (dialog==null){
            dialog=new FeedbackDialogFragment(context);
        }
        dialog.show(fragmentManager,TAG);
        return dialog;
    }

    public FeedbackDialogFragment(Context context) {
        this.context = context;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.HomeTheme);
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        bind= FeedbackDialogFragmentBinding.inflate(getLayoutInflater());
        View view = bind.getRoot();

        bind.closeBtn.setOnClickListener(v->{
            if (getActivity() != null)
                getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
            dismiss();
            dialog=null;
        });

        bind.submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String description = bind.description.getText().toString().trim();
                if (description.isEmpty()){
                    Toast.makeText(context, "Type your feedback and proceed with submit!", Toast.LENGTH_SHORT).show();
                }else{
                    bind.progress.setVisibility(View.VISIBLE);
                    ZEGOSDKManager.getInstance().uploadLog(new ZEGOSDKCallBack() {
                        @Override
                        public void onResult(int errorCode, String message) {
                            bind.progress.setVisibility(View.GONE);
                            Log.e(TAG, "onLogUploaded: ::::::::"+errorCode+":::::"+message);
                            Toast.makeText(context, ""+message, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });

        return view;
    }
}
