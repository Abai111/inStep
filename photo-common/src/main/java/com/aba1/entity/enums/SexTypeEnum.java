package com.aba1.entity.enums;

public enum SexTypeEnum {
    FEMALE(0, "female", "女"),
    MAN(1, "man", "男"),

    UNKNOWN(2, "unknown", "未知");

    private final int code;
    private final String value;
    private final String desc;

    SexTypeEnum(int code, String value, String desc) {
        this.code = code;
        this.value = value;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }
}
