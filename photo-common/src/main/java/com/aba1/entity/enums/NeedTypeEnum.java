package com.aba1.entity.enums;

public enum NeedTypeEnum {
    /**
     * 模特
     */
    MODEL(0),
    /**
     * 摄影
     */
    PHOTOGRAPHER(1);

    private final int value;

    NeedTypeEnum(int i) {
        this.value = i;
    }

    public int getValue() {
        return value;
    }
}
