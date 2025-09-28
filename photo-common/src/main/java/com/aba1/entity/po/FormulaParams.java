package com.aba1.entity.po;

import java.io.Serializable;


/**
 * 公式参数表
 */
public class FormulaParams implements Serializable {


    /**
     * 参数ID
     */
    private Long id;

    /**
     * 参数值
     */
    private String paramKey;

    /**
     * 参数含义
     */
    private String paramInfo;

    /**
     * 参数类型 1：变量 2：函数
     */
    private Integer paramType;

    /**
     * 计算类型 1：帖子 2：评论
     */
    private Integer countType;

    /**
     * 参数个数
     */
    private Integer parameterCount;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getParamKey() {
        return paramKey;
    }

    public void setParamKey(String paramKey) {
        this.paramKey = paramKey;
    }

    public String getParamInfo() {
        return paramInfo;
    }

    public void setParamInfo(String paramInfo) {
        this.paramInfo = paramInfo;
    }

    public Integer getParamType() {
        return paramType;
    }

    public void setParamType(Integer paramType) {
        this.paramType = paramType;
    }

    public Integer getCountType() {
        return countType;
    }

    public void setCountType(Integer countType) {
        this.countType = countType;
    }

    public Integer getParameterCount() {
        return parameterCount;
    }

    public void setParameterCount(Integer parameterCount) {
        this.parameterCount = parameterCount;
    }

    @Override
    public String toString() {
        return "参数ID:" + (id == null ? "空" : id) + "，参数值:" + (paramKey == null ? "空" : paramKey) + "，参数含义:" + (paramInfo == null ? "空" : paramInfo) + "，参数类型:" + (paramType == null ? "空" : paramType) + "，计算类型:" + (countType == null ? "空" : countType) + "，参数个数:" + (parameterCount == null ? "空" : parameterCount);
    }
}
