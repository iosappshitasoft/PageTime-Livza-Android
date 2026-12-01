
package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HashTagResponse {

    @SerializedName("result")
    private List<Result> result;
    @SerializedName("status")
    private String status;
    @SerializedName("message")
    private String message;

    public List<Result> getResult() {
        return result;
    }

    public void setResult(List<Result> result) {
        this.result = result;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public class Result {

        @SerializedName("count")
        private String count;
        @SerializedName("name")
        private String name;

        public String getCount() {
            return count;
        }

        public void setCount(String count) {
            this.count = count;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

    }
}
