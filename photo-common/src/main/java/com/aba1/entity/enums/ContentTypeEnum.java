package com.aba1.entity.enums;

/**
 * 内容类型枚举
 */
public enum ContentTypeEnum {

    POST("post", "动态帖子"),
    COMMENT("comment", "评论"),
    WANTED("wanted", "招募");

    private final String type;
    private final String desc;

    ContentTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static ContentTypeEnum getByType(String type) {
        for (ContentTypeEnum contentType : ContentTypeEnum.values()) {
            if (contentType.getType().equals(type)) {
                return contentType;
            }
        }
        return null;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
