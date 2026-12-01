package com.app.pagetime.helper;


import com.app.pagetime.model.ProfileResponse;

public interface FollowUpdatedListener {
        void onFollowUpdated(ProfileResponse profileResponse);
    }