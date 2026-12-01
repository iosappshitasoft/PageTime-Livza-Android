package com.cashgate.chobi.model;


import com.cashgate.chobi.utils.Constants;
import com.google.gson.annotations.Expose;

public class BaseResponse {

    @Expose
    private String status;

    public boolean isSuccessFul() {
        return status != null && status.equals(Constants.TAG_TRUE);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
