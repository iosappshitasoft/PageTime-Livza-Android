package com.cashgate.chobi.helper.callback;

import com.cashgate.chobi.chobi.home.FollowingProfileUpdate;

public interface ProfileImageClickListener {
    void onUserClicked(Boolean isClicked, FollowingProfileUpdate profileUpdate);
}