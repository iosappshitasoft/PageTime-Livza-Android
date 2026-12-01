package com.cashgate.chobi.chobi;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.cashgate.chobi.external.KeyboardUtils;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.callback.OnOkClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.SignInRequest;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import es.dmoral.toasty.Toasty;

public class DialogProfile extends DialogFragment {

    private static final String TAG = DialogProfile.class.getSimpleName();
    private TextView txtTitle;
    private TextView txtName;
    private EditText edtName;
    private TextView txtGender;
    private RadioButton btnMale;
    private RadioButton btnFemale;
    private TextView txtDob;
    private EditText edtDob;
    private LinearLayout profileLayout;
    private Button btnNext;
    private ProgressBar progressBar;

    private DatePickerDialog mDatePickerDialog;
    private String strAge, strDob, strLocation = null;
    private boolean isKeyboardOpen = false, genderSelection = false;
    private OnOkClickListener callBack;
    private Context context;
    private DisplayMetrics displayMetrics;

    /*@Override
    public int getTheme() {
        return R.style.MyCustomTheme;
    }*/

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        /*dialog = new Dialog(getActivity(), R.style.MyCustomTheme);*/

        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            /*getActivity().getWindow().getAttributes().windowAnimations = R.style.MyCustomTheme;*/
            dialog.getWindow().setWindowAnimations(R.style.AlertDialog);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.colorBlack)));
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
        View itemView = inflater.inflate(R.layout.dialog_profile, container, false);
        findViews(itemView);
        displayMetrics = new DisplayMetrics();
        getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        edtName.setFilters(new InputFilter[]{AppUtils.SPECIAL_CHARACTERS_FILTER, new InputFilter.LengthFilter(Constants.MAX_LENGTH_NAME)});
        if (SharedPref.getString(SharedPref.FACEBOOK_NAME, null) != null) {
            edtName.setText(SharedPref.getString(SharedPref.FACEBOOK_NAME, null));
        }
        progressBar.setIndeterminate(true);
        KeyboardUtils.addKeyboardToggleListener(getActivity(), isVisible -> isKeyboardOpen = isVisible);
        edtName.requestFocus();
        edtName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    edtName.setGravity(Gravity.START);
                } else {
                    edtName.setGravity(Gravity.END);
                }
            }
        });

        return itemView;

    }

    private void findViews(View view) {
        txtTitle = view.findViewById(R.id.txtTitle);
        txtName = view.findViewById(R.id.txtName);
        edtName = view.findViewById(R.id.edtName);
        txtGender = view.findViewById(R.id.txtGender);
        btnMale = view.findViewById(R.id.btnMale);
        btnFemale = view.findViewById(R.id.btnFemale);
        txtDob = view.findViewById(R.id.txtDob);
        edtDob = view.findViewById(R.id.edtDob);
        profileLayout = view.findViewById(R.id.profileLayout);
        btnNext = view.findViewById(R.id.btnNext);
        progressBar = view.findViewById(R.id.progressBar);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initClickListeners();

        if (LocaleManager.isRTL()) {
            // edtName.setGravity(Gravity.END);
        }
    }

    private void initClickListeners() {
        edtDob.setShowSoftInputOnFocus(false);
        edtDob.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                v.onTouchEvent(event);
                InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
                if (MotionEvent.ACTION_UP == event.getAction()) {
                    Locale.setDefault(Locale.ENGLISH);
                    openDateDialog();
                }
//                hideKeyboardFragment(requireContext(), requireView());
                return true;
            }
        });
//        edtDob.setOnClickListener(this);
        txtDob.setOnClickListener(v->{
            InputMethodManager imm = (InputMethodManager) edtDob.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(edtDob.getWindowToken(), 0);
            }
            Locale.setDefault(Locale.ENGLISH);
            openDateDialog();
        });

        btnNext.setOnClickListener(v->{
            if (TextUtils.isEmpty(edtName.getText().toString().trim())) {
                edtName.getText().clear();
                edtName.setError(context.getString(R.string.enter_name));
            } else if(edtName.getText().toString().length() < 4){
                showErrorToast("Name must be 4 characters and above!");
            }else if (TextUtils.isEmpty(edtDob.getText().toString().trim())) {
                App.hideKeyboardFragment(requireContext(), requireView());
                edtDob.getText().clear();
                edtDob.setError(context.getString(R.string.enter_date_of_birth));
            } else if (!genderSelection) {
                if (isKeyboardOpen) {
                    showErrorToast(getResources().getString(R.string.gender_alert));
                    //  App.makeCustomToast(getString(R.string.gender_alert));
                } else {
                    showErrorToast(getResources().getString(R.string.gender_alert));
                    // App.makeToast(getString(R.string.gender_alert));
                }
            } else {
                String languageToLoad  = LocaleManager.getLanguageCode(getActivity()); // your language
                Log.d(TAG, "onClick_languageToLoad: "+languageToLoad);
                Locale locale = new Locale(languageToLoad);
                Locale.setDefault(locale);
                Configuration config = new Configuration();
                config.locale = locale;
                this.getResources().updateConfiguration(config,
                        this.getResources().getDisplayMetrics());
                App.hideKeyboardFragment(requireContext(), requireView());
                edtName.setError(null);
                final String deviceId = Settings.Secure.getString(getActivity().getContentResolver(), Settings.Secure.ANDROID_ID);

                SignInRequest request = new SignInRequest();
                request.setLoginId(GetSet.getLoginId());
                request.setType(GetSet.getLoginType());
                request.setMailId(SharedPref.getString(SharedPref.FACEBOOK_EMAIL, ""));
                request.setName(edtName.getText().toString());
                request.setAge(strAge);
                request.setDob(strDob);
                request.setGender(btnMale.isChecked() ? Constants.TAG_MALE : Constants.TAG_FEMALE);
                request.setLocation(strLocation);
                request.setDevice_id(deviceId);
                callBack.onOkClicked(request, "");
            }
        });

        btnMale.setOnClickListener(v->{
            genderSelection = true;
//                edtName.setCursorVisible(false);
            edtName.clearFocus();
            if (isKeyboardOpen) {
                showErrorToast(getResources().getString(R.string.male));
                //App.makeCustomToast(getString(R.string.male));
            } else {
                showErrorToast(getResources().getString(R.string.male));
                //  App.makeToast(getString(R.string.male));
            }
        });

        btnFemale.setOnClickListener(v->{
            genderSelection = true;
//                edtName.setCursorVisible(false);
            edtName.clearFocus();
            if (isKeyboardOpen) {
                //App.makeCustomToast(getString(R.string.female));
                showErrorToast(getResources().getString(R.string.female));
            } else {
                showErrorToast(getResources().getString(R.string.female));
                //App.makeToast(getString(R.string.female));
            }
        });

        edtName.setOnClickListener(v->{
            //                edtName.setCursorVisible(true);
            edtName.requestFocus();
        });
        txtName.setOnClickListener(v->{
            //                edtName.setCursorVisible(true);
            edtName.requestFocus();
        });

    }


    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*setStyle(STYLE_NO_TITLE, R.style.AlertDialog);*/


    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    public void setCallBack(OnOkClickListener callBack) {
        this.callBack = callBack;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    private void showErrorToast(String message) {
        Context safeContext = context != null ? context : getContext();
        if (safeContext != null) {
            Toasty.error(safeContext, message, Toasty.LENGTH_SHORT).show();
        }
    }

    private void openDateDialog() {
        String languageToLoad  = "en"; // your language
        Locale locale = new Locale(languageToLoad);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        this.getResources().updateConfiguration(config,
                this.getResources().getDisplayMetrics());

        Locale.setDefault(Locale.ENGLISH);
        //Locale locale = new Locale("en");
        //Locale.setDefault(locale);

        Calendar calendar = Calendar.getInstance();
        Calendar cal = Calendar.getInstance();


        cal.set(cal.get(Calendar.YEAR) - Constants.MIN_AGE, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), 0);
        long maxDate = cal.getTimeInMillis();
        calendar.setTimeInMillis(maxDate);

        mDatePickerDialog = new DatePickerDialog(context, R.style.DatePickerTheme, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Locale.setDefault(Locale.ENGLISH);
                Locale locale = new Locale("en");
                Locale.setDefault(locale);
                Calendar newCalendar = Calendar.getInstance();
                newCalendar.set(year, monthOfYear, dayOfMonth);
                final Date newDate = newCalendar.getTime();

                SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);

                strAge = "" + AppUtils.calculateAge(newDate);
                strDob = displayFormat.format(newDate);
                edtDob.setText(strDob);
                edtDob.setError(null);
                if (TextUtils.isEmpty(edtName.getText())) {
//                    edtName.setCursorVisible(true);
                    edtName.requestFocus();
                }
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        mDatePickerDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                if (TextUtils.isEmpty(edtDob.getText())) {
                    edtDob.requestFocus();
                } else {
                    edtDob.setCursorVisible(false);
                    if (TextUtils.isEmpty(edtName.getText())) {
                        edtName.requestFocus();
                    }
                }
            }
        });
        mDatePickerDialog.getDatePicker().setMaxDate(maxDate);
        mDatePickerDialog.getDatePicker().getTouchables().get(0).performClick();
        mDatePickerDialog.show();

        // button colors
        mDatePickerDialog.getButton(DatePickerDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));

        mDatePickerDialog.getButton(DatePickerDialog.BUTTON_NEGATIVE)
                .setTextColor(ContextCompat.getColor(context, R.color.colorBlack));
    }

    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        if (getActivity() != null)
            getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        btnNext.setEnabled(false);
    }

    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
        btnNext.setEnabled(true);
        if (getActivity() != null)
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }
}
