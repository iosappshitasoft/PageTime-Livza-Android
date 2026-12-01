package com.cashgate.chobi.chobi;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.databinding.DialogFundsAlertBinding;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;


public class DialogCreditGems extends DialogFragment {

    private Context context;
    private OnOkCancelClickListener callBack;
    private String message = "";

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.colorTransparent)));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            Window window = dialog.getWindow();
            WindowManager.LayoutParams wlp = window.getAttributes();
            wlp.gravity = Gravity.CENTER;
            // wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
            window.setAttributes(wlp);
        }
    }

    private DialogFundsAlertBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup
            container, @Nullable Bundle savedInstanceState) {
        View itemView = inflater.inflate(R.layout.dialog_funds_alert, container, false);
        binding = DialogFundsAlertBinding.bind(itemView);
        initView();
        return itemView;
    }

    private void initView() {
        binding.txtTitle.setVisibility(View.GONE);
        binding.btnNo.setVisibility(View.GONE);
        binding.txtDescription.setVisibility(View.VISIBLE);
        if (message.equals(getString(R.string.filter_error_message))) {
            binding.txtDescription.setTextSize(18);
            Glide.with(context)
                    .load(R.mipmap.ic_launcher)
                    .apply(new RequestOptions().transform(new CircleCrop()))
                    .into(binding.dimenImage);
            binding.dimenImage.setVisibility(View.VISIBLE);
        } else if (message.equals(getString(R.string.no_user_message))) {
            Glide.with(context)
                    .load(R.mipmap.ic_launcher)
                    .apply(new RequestOptions().transform(new CircleCrop()))
                    .into(binding.dimenImage);
            binding.txtDescription.setVisibility(View.GONE);
            binding.txtTitle.setVisibility(View.VISIBLE);
            binding.txtTitle.setText(message);
            binding.dimenImage.setVisibility(View.VISIBLE);
        } else if (message.equals(getString(R.string.you_dont_have_any_gifts))) {
            binding.txtDescription.setVisibility(View.GONE);
            binding.txtTitle.setVisibility(View.VISIBLE);
            binding.txtTitle.setText(message);
            binding.dimenImage.setImageDrawable(context.getDrawable(R.drawable.gift_primary));
            binding.dimenImage.setVisibility(View.VISIBLE);
        } else if (message.equals(getString(R.string.gems_purchase_response))) {
            binding.txtDescription.setVisibility(View.GONE);
            binding.txtTitle.setVisibility(View.VISIBLE);
            binding.txtTitle.setText(message);
            binding.dimenImage.setVisibility(View.VISIBLE);
            binding.dimenImage.setImageDrawable(context.getDrawable(R.drawable.coin));
        }
        else if (message.equals(getString(R.string.request_sent_successfully))) {
            binding.txtDescription.setVisibility(View.GONE);
            binding.txtTitle.setVisibility(View.VISIBLE);
            binding.txtTitle.setText(message);
            binding.dimenImage.setVisibility(View.VISIBLE);
            binding.dimenImage.setImageResource(R.drawable.blue_gift);
        }

        else {
            binding.txtDescription.setTextSize(24);
        }
        binding.txtDescription.setText(message);
        binding.txtDescription.setTextColor(getResources().getColor(R.color.colorBlack));

        binding.btnOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //callBack.onOkClicked("");
                //Aug10
                if (callBack != null) {
                    callBack.onOkClicked("");
                } else {
                    dismiss();
                }
            }
        });
        binding.btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               // callBack.onCancelClicked("");
                if (callBack != null) {
                    callBack.onCancelClicked("");
                } else {
                    dismiss();
                }
            }
        });
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setCallBack(OnOkCancelClickListener callBack) {
        this.callBack = callBack;
    }



    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
