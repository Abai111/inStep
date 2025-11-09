package com.aba1.entity.enums;

public enum ReadStatusEnum {
    /**
     * 未读
     */
    UNREAD(0),
    /**
     * 已读
     */
    READ(1);
    private final int value;

    ReadStatusEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
