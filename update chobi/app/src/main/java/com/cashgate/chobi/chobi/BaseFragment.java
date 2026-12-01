package com.cashgate.chobi.chobi;

import androidx.fragment.app.Fragment;

import com.cashgate.chobi.helper.callback.OnBackPressedListener;

public class BaseFragment extends Fragment implements OnBackPressedListener {

    @Override
    public boolean onBackPressed() {
        return false;
    }
}