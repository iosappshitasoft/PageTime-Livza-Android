package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

public class InitiateBattleResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("pk_id")
    private String pkId;

    @SerializedName("battle_id")
    private String battleId;

    @SerializedName("message")
    private String message;

    public String getStatus() {
        return status;
    }

    public String getPkId() {
        return pkId != null ? pkId : "";
    }

    public String getBattleId() {
        return battleId != null ? battleId : "";
    }

    public String getMessage() {
        return message != null ? message : "";
    }

    public boolean isSuccessful() {
        return "true".equalsIgnoreCase(status) || "200".equalsIgnoreCase(status) || "1".equalsIgnoreCase(status);
    }
}
