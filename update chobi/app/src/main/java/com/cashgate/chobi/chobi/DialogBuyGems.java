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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;
import com.makeramen.roundedimageview.RoundedImageView;


public class DialogBuyGems extends DialogFragment {

    private static final String TAG = DialogBuyGems.class.getSimpleName();

    TextView txtTitle;

    RoundedImageView dimenImage;

    TextView txtDescription;

    Button btnOkay;

    Button btnNo;
    private Context context;
    private OnOkCancelClickListener callBack;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        return dialog;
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

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup
            container, @Nullable Bundle savedInstanceState) {
        View itemView = inflater.inflate(R.layout.dialog_funds_alert, container, false);
        txtTitle = itemView.findViewById(R.id.txtTitle);
        dimenImage = itemView.findViewById(R.id.dimenImage);
        txtDescription = itemView.findViewById(R.id.txt_description);
        btnOkay = itemView.findViewById(R.id.btnOkay);

        btnNo = itemView.findViewById(R.id.btnNo);

        btnOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callBack.onOkClicked(null);
            }
        });

        btnOkay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callBack.onCancelClicked(null);
            }
        });
        initView();

        return itemView;
    }

    private void initView() {
        btnNo.setText(context.getString(R.string.not_now));
        btnOkay.setText(context.getString(R.string.buy_gems));
        txtDescription.setVisibility(View.GONE);
        txtTitle.setTextSize(24);
        txtTitle.setText(R.string.insufficient_funds);
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setCallBack(OnOkCancelClickListener callBack) {
        this.callBack = callBack;
    }


}
