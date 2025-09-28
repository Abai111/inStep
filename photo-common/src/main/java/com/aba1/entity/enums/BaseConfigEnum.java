package com.aba1.entity.enums;

public enum BaseConfigEnum {

    POST("帖子热度计算公式"),
    COMMENT("评论热度计算公式");

    private String msg;

    BaseConfigEnum(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
