package com.cashgate.chobi.model;

import java.util.List;

public class GetFilterResponse {

    private String status;
    private List<ResultBlock> result;
    private Models models;

    public String getStatus() {
        return status;
    }

    public List<ResultBlock> getResult() {
        return result;
    }

    public Models getModels() {
        return models;
    }

    /**
     * New API shape:
     * result: [
     *   { filters: [ { title: "Mood", result: [FilterItem...] }, ... ] },
     *   { makeup:  [ { title: "...", result: [MakeupItem...] }, ... ] }
     * ]
     */
    public static class ResultBlock {
        private List<FilterGroup> filters;
        private List<MakeupGroup> makeup;
        private List<BeautyGroup> beauty;

        public List<FilterGroup> getFilters() {
            return filters;
        }

        public List<MakeupGroup> getMakeup() {
            return makeup;
        }

        public List<BeautyGroup> getBeauty() {
            return beauty;
        }
    }

    public static class FilterGroup {
        private String title;
        private List<FilterItem> result;

        public String getTitle() {
            return title;
        }

        public List<FilterItem> getResult() {
            return result;
        }
    }

    public static class MakeupGroup {
        private String title;
        private List<FilterItem> result;

        public String getTitle() {
            return title;
        }

        public List<FilterItem> getResult() {
            return result;
        }
    }

    public static class BeautyGroup {
        private String title;
        private List<FilterItem> result;

        public String getTitle() {
            return title;
        }

        public List<FilterItem> getResult() {
            return result;
        }
    }

    public static class Models {
        private ModelBundle model_bundle;
        private String ms_face;
        private String ms_humansegment_small;

        public ModelBundle getModel_bundle() {
            return model_bundle;
        }

        public String getMs_face() {
            return ms_face;
        }

        public String getMs_humansegment_small() {
            return ms_humansegment_small;
        }
    }

    public static class ModelBundle {
        private String advancedbeaty;
        private String facecommon;
        private String fakeface;
        private String ms_avatar;
        private String ms_eyecontour;
        private String ms_face;
        private String ms_hand_common;
        private String ms_humansegment_medium;
        private String ms_humansegment_small;
        private String ms_skysegment;

        public String getAdvancedbeaty() {
            return advancedbeaty;
        }

        public String getFacecommon() {
            return facecommon;
        }

        public String getFakeface() {
            return fakeface;
        }

        public String getMs_avatar() {
            return ms_avatar;
        }

        public String getMs_eyecontour() {
            return ms_eyecontour;
        }

        public String getMs_face() {
            return ms_face;
        }

        public String getMs_hand_common() {
            return ms_hand_common;
        }

        public String getMs_humansegment_medium() {
            return ms_humansegment_medium;
        }

        public String getMs_humansegment_small() {
            return ms_humansegment_small;
        }

        public String getMs_skysegment() {
            return ms_skysegment;
        }
    }

    // 🔹 Inner FilterItem Class
    public static class FilterItem {
        private String _id;
        private String name;
        private String category_id;
        private String category_name;
        private String folder;
        private String videofx_path;
        private String json1_path;
        private String json2_path;
        private String license_path;
        private String video_path;
        private String image_path;
        private String created_at;
        private String updated_at;
        private String makeup_path;
        private String makeup_json_path;
        private String extra_json_path;
        private String facesmash_path;

        public String get_id() {
            return _id;
        }

        public String getName() {
            return name;
        }

        public String getCategory_id() {
            return category_id;
        }

        public String getCategory_name() {
            return category_name;
        }

        public String getFolder() {
            return folder;
        }

        public String getVideofx_path() {
            return videofx_path;
        }

        public String getJson1_path() {
            return json1_path;
        }

        public String getJson2_path() {
            return json2_path;
        }

        public String getLicense_path() {
            return license_path;
        }

        public String getVideo_path() {
            return video_path;
        }

        public String getImage_path() {
            return image_path;
        }

        public String getCreated_at() {
            return created_at;
        }

        public String getUpdated_at() {
            return updated_at;
        }

        public String getMakeup_path() {
            return makeup_path;
        }

        public String getMakeup_json_path() {
            return makeup_json_path;
        }

        public String getExtra_json_path() {
            return extra_json_path;
        }

        public String getFacesmash_path() {
            return facesmash_path;
        }
    }
}