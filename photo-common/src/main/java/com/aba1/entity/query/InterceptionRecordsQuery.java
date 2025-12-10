package com.aba1.entity.query;


/**
 * 拦截记录表参数
 */
public class InterceptionRecordsQuery extends BaseParam {


    /**
     * 拦截记录ID
     */
    private Long id;

    /**
     * 类型
     */
    private String interceptionType;

    private String interceptionTypeFuzzy;

    /**
     * 拦截对象ID
     */
    private Long interceptionId;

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

    public String getInterceptionTypeFuzzy() {
        return this.interceptionTypeFuzzy;
    }

    public void setInterceptionTypeFuzzy(String interceptionTypeFuzzy) {
        this.interceptionTypeFuzzy = interceptionTypeFuzzy;
    }

    public Long getInterceptionId() {
        return this.interceptionId;
    }

    public void setInterceptionId(Long interceptionId) {
        this.interceptionId = interceptionId;
    }

}
