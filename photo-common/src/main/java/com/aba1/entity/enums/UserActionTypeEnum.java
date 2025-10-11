package com.aba1.entity.enums;

public enum UserActionTypeEnum {
    COMMENT_LIKE(0, "like_count", "评论喜欢点赞"),
    COMMENT_HATE(1, "hate_count", "评论讨厌"),

    POST_LIKE(2, "like_count", "帖子喜欢点赞"),

    POST_COLLECT(3, "collect_count", "帖子收藏"),

    POST_COMMENT(4, "comment_count", "帖子评论数");

    private final int type;
    private final String fieldName;
    private final String desc;

    UserActionTypeEnum(int type, String fieldName, String desc) {
        this.type = type;
        this.fieldName = fieldName;
        this.desc = desc;
    }

    public int getType() {
        return type;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getDesc() {
        return desc;
    }
}

