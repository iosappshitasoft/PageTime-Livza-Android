
package com.app.pagetime.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import com.app.pagetime.utils.HelpContentHelper;

import java.util.List;

public class HelpResponse {

    @SerializedName("help_list")
    private List<HelpList> helpList;
    @Expose
    private String status;

    public List<HelpList> getHelpList() {
        return helpList;
    }

    public void setHelpList(List<HelpList> helpList) {
        this.helpList = helpList;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public class HelpList {

        @SerializedName("help_descrip")
        private String helpDescription;
        @SerializedName("help_title")
        private String helpTitle;
        @SerializedName("en")
        private LocalizedHelp en;
        @SerializedName("fr")
        private LocalizedHelp fr;
        @SerializedName("ar")
        private LocalizedHelp ar;

        public LocalizedHelp getEn() {
            return en;
        }

        public void setEn(LocalizedHelp en) {
            this.en = en;
        }

        public LocalizedHelp getFr() {
            return fr;
        }

        public void setFr(LocalizedHelp fr) {
            this.fr = fr;
        }

        public LocalizedHelp getAr() {
            return ar;
        }

        public void setAr(LocalizedHelp ar) {
            this.ar = ar;
        }

        public String getLocalizedTitle(android.content.Context context) {
            return HelpContentHelper.getTitle(context, helpTitle, en, fr, ar);
        }

        public String getLocalizedDescription(android.content.Context context) {
            return HelpContentHelper.getDescription(context, helpDescription, en, fr, ar);
        }

        public String getHelpDescrip() {
            return helpDescription;
        }

        public void setHelpDescrip(String helpDescrip) {
            this.helpDescription = helpDescrip;
        }

        public String getHelpTitle() {
            return helpTitle;
        }

        public void setHelpTitle(String helpTitle) {
            this.helpTitle = helpTitle;
        }

    }

}
