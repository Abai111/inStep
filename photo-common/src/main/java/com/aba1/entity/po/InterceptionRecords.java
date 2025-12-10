package com.aba1.entity.po;

import java.io.Serializable;


/**
 * 拦截记录表
 */
public class InterceptionRecords implements Serializable {


    /**
     * 拦截记录ID
     */
    private Long id;

    /**
     * 类型
     */
    private String interceptionType;

    /**
     * 拦截对象ID
     */
    private Long interceptionId;

    /**
     * 拦截文本
     */
    private String interceptionText;

    /**
     * 拦截文本
     */
    public String getInterceptionText() {
        return this.interceptionText;
    }

    public void setInterceptionText(String interceptionText) {
        this.interceptionText = interceptionText;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInterceptionType() {
        return this.interceptionType;
    }

    public void setInterceptionType(String interceptionType) {
        this.interceptionType = interceptionType;
    }

    public Long getInterceptionId() {
        return this.interceptionId;
    }

    public void setInterceptionId(Long interceptionId) {
        this.interceptionId = interceptionId;
    }

    @Override
    public String toString() {
        return "拦截记录ID:" + (id == null ? "空" : id) + "，类型:" + (interceptionType == null ? "空" : interceptionType) + "，拦截对象ID:" + (interceptionId == null ? "空" : interceptionId);
    }
}
