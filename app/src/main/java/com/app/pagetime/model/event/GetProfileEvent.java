package com.app.pagetime.model.event;

import com.app.pagetime.model.ProfileResponse;

public class GetProfileEvent {
    private ProfileResponse profileResponse;

    public ProfileResponse getProfileResponse() {
        return profileResponse;
    }

    public void setProfileResponse(ProfileResponse profileResponse) {
        this.profileResponse = profileResponse;
    }
}
