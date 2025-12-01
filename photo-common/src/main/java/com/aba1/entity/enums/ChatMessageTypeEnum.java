package com.aba1.entity.enums;

/**
 * 聊天消息类型枚举
 */
public enum ChatMessageTypeEnum {

    /**
     * 文本消息
     */
    TEXT(1, "文本消息"),

    /**
     * 其他消息
     */
    IMAGE(2, "其他"),

    /**
     * 系统消息
     */
    SYSTEM(3, "系统消息"),

    /**
     * 心跳消息
     */
    HEARTBEAT(100, "心跳消息"),

    /**
     * 连接认证消息
     */
    AUTH(101, "连接认证消息"),

    /**
     * 用户在线状态消息
     */
    ONLINE_STATUS(102, "用户在线状态消息"),

    /**
     * 合作邀请消息（招募发布者发送给响应者）
     */
    COOPERATION_INVITE(4, "合作邀请消息"),

    /**
     * 合作确认消息（响应者同意合作后发送）
     */
    COOPERATION_CONFIRM(5, "合作确认消息");

    private final Integer type;
    private final String desc;

    ChatMessageTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static ChatMessageTypeEnum getByType(Integer type) {
        for (ChatMessageTypeEnum value : values()) {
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