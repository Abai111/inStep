package com.aba1.entity.enums;

public enum WantedTypeEnum {
    /**
     * 互勉
     */
    FREE(0),
    /**
     * 接单
     */
    WANTED(1);

    private final int value;

    WantedTypeEnum(int i) {
        this.value = i;
    }

    public int getValue() {
        return value;
    }
}
