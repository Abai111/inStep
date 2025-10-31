package com.aba1.entity.enums;

public enum UserActionTypeEnum {
    COMMENT_LIKE(0, "like_count", "评论喜欢点赞"),

    COMMENT_HATE(1, "hate_count", "评论讨厌"),

    POST_LIKE(2, "like_count", "帖子喜欢点赞"),

    POST_COLLECT(3, "collect_count", "帖子收藏"),

    POST_COMMENT(4, "comment_count", "帖子评论数");

    private final Integer type;
    private final String fieldName;
    private final String field;

    UserActionTypeEnum(Integer type, String fieldName, String desc) {
        this.type = type;
        this.fieldName = fieldName;
        this.field = desc;
    }

    public static UserActionTypeEnum getByType(Integer type) {
        for (UserActionTypeEnum item : UserActionTypeEnum.values()) {
            if (item.getType().equals(type)) {
                return item;
            }
        }
        return null;
    }

    public Integer getType() {
        return type;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getField() {
        return field;
    }

}

