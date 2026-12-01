package com.app.pagetime.model;

import com.google.gson.annotations.SerializedName;

public class LocalizedHelp {

    @SerializedName("help_title")
    private String helpTitle;
    @SerializedName("help_descrip")
    private String helpDescrip;

    public String getHelpTitle() {
        return helpTitle;
    }

    public void setHelpTitle(String helpTitle) {
        this.helpTitle = helpTitle;
    }

    public String getHelpDescrip() {
        return helpDescrip;
    }

    public void setHelpDescrip(String helpDescrip) {
        this.helpDescrip = helpDescrip;
    }
}
