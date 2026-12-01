package com.cashgate.chobi.model.event;

import com.cashgate.chobi.model.ProfileResponse;

public class GetProfileEvent {
    private ProfileResponse profileResponse;

    public ProfileResponse getProfileResponse() {
        return profileResponse;
    }

    public void setProfileResponse(ProfileResponse profileResponse) {
        this.profileResponse = profileResponse;
    }
}
