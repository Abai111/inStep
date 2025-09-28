package com.aba1.entity.enums;

public enum CountTypeEnum {
    /**
     * 帖子
     */
    POST(1, "帖子"),

    /**
     * 评论
     */
    COMMENT(2, "评论");

    private final Integer code;
    private final String info;

    CountTypeEnum(Integer code, String info) {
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
