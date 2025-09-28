package com.aba1.entity.enums;

public enum ParamTypeEnum {
    /**
     * 变量
     */
    VARIABLE(1, "变量"),

    /**
     * 函数
     */
    FUNCTION(2, "函数");

    private final Integer code;
    private final String info;

    ParamTypeEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
