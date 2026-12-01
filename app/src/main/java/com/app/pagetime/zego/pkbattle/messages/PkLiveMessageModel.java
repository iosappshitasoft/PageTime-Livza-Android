package com.app.pagetime.zego.pkbattle.messages;

public class PkLiveMessageModel {

    public static final int TYPE_TIP = 1;
    public static final int TYPE_JOIN = 2;
    public static final int TYPE_COMMENT = 3;
    public static final int TYPE_GIFT = 4;

    private final int type;
    private final int iconRes;
    private final String title;
    private final int titleColor;
    private final String body;
    private final String joinPrefix;
    private final String joinUserName;
    private final int joinUserColor;
    private final String joinSuffix;
    private final String commentUserName;
    private final String commentMessage;
    private final String giftSenderName;
    private final String giftBody;
    private final String giftIconUrl;

    private PkLiveMessageModel(int type, int iconRes, String title, int titleColor, String body,
                              String joinPrefix, String joinUserName, int joinUserColor, String joinSuffix,
                              String commentUserName, String commentMessage,
                              String giftSenderName, String giftBody, String giftIconUrl) {
        this.type = type;
        this.iconRes = iconRes;
        this.title = title;
        this.titleColor = titleColor;
        this.body = body;
        this.joinPrefix = joinPrefix;
        this.joinUserName = joinUserName;
        this.joinUserColor = joinUserColor;
        this.joinSuffix = joinSuffix;
        this.commentUserName = commentUserName;
        this.commentMessage = commentMessage;
        this.giftSenderName = giftSenderName;
        this.giftBody = giftBody;
        this.giftIconUrl = giftIconUrl;
    }

    public static PkLiveMessageModel tip(int iconRes, String title, int titleColor, String body) {
        return new PkLiveMessageModel(TYPE_TIP, iconRes, title, titleColor, body,
                null, null, 0, null, null, null, null, null, null);
    }

    public static PkLiveMessageModel join(String prefix, String userName, int userColor, String suffix) {
        return new PkLiveMessageModel(TYPE_JOIN, 0, null, 0, null,
                prefix, userName, userColor, suffix, null, null, null, null, null);
    }

    public static PkLiveMessageModel comment(String userName, String message) {
        return new PkLiveMessageModel(TYPE_COMMENT, 0, null, 0, null,
                null, null, 0, null, userName, message, null, null, null);
    }

    /**
     * Gift chat bubble — matches iOS: {@code Sender: Sent Rose to Receiver} + gift icon.
     */
    public static PkLiveMessageModel gift(String senderName, String body, String giftIconUrl) {
        return new PkLiveMessageModel(TYPE_GIFT, 0, null, 0, null,
                null, null, 0, null, null, null, senderName, body, giftIconUrl);
    }

    public int getType() {
        return type;
    }

    public int getIconRes() {
        return iconRes;
    }

    public String getTitle() {
        return title;
    }

    public int getTitleColor() {
        return titleColor;
    }

    public String getBody() {
        return body;
    }

    public String getJoinPrefix() {
        return joinPrefix;
    }

    public String getJoinUserName() {
        return joinUserName;
    }

    public int getJoinUserColor() {
        return joinUserColor;
    }

    public String getJoinSuffix() {
        return joinSuffix;
    }

    public String getCommentUserName() {
        return commentUserName;
    }

    public String getCommentMessage() {
        return commentMessage;
    }

    public String getGiftSenderName() {
        return giftSenderName;
    }

    public String getGiftBody() {
        return giftBody;
    }

    public String getGiftIconUrl() {
        return giftIconUrl;
    }
}
