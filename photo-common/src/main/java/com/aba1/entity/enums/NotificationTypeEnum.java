package com.aba1.entity.enums;

/**
 * 系统通知类型枚举
 */
public enum NotificationTypeEnum {
    /**
     * 系统消息
     */
    SYSTEM(1, "系统消息"),

    /**
     * 点赞
     */
    LIKE(2, "点赞"),

    /**
     * 收藏
     */
    COLLECT(3, "收藏"),

    /**
     * 评论
     */
    COMMENT(4, "评论"),

    /**
     * 关注
     */
    FOLLOW(5, "关注"),

    /**
     * 回复
     */
    REPLY(6, "回复");

    private final Integer type;
    private final String desc;

    NotificationTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static NotificationTypeEnum getByType(Integer type) {
        for (NotificationTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
