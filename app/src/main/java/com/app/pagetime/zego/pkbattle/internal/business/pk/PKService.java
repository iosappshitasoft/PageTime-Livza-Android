package com.app.pagetime.zego.pkbattle.internal.business.pk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stub of Chobi PKService for Express SDK compile.
 * Full PK battle logic will be ported with the PK livestream module.
 */
public class PKService {

    public PKBattleInfo pkBattleInfo;

    public PKBattleInfo getPKBattleInfo() {
        return pkBattleInfo;
    }

    /** Minimal stub used by ExpressService room-user updates. */
    public static class PKBattleInfo {
        public String requestID;
        public ArrayList<Object> pkUserList;
        public ArrayList<Object> pkAcceptedUsersList = new ArrayList<>();

        public List<?> getAcceptedPkUserList() {
            if (pkAcceptedUsersList == null) {
                return Collections.emptyList();
            }
            return pkAcceptedUsersList;
        }
    }
}
