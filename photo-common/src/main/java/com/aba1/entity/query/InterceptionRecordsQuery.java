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

    /**
     * 拦截文本
     */
    private String interceptionText;
    /**
     * 拦截文本模糊查询
     */
    private String interceptionTextFuzzy;

    /**
     * 拦截文本
     */
    public String getInterceptionText() {
        return this.interceptionText;
    }

    public void setInterceptionText(String interceptionText) {
        this.interceptionText = interceptionText;
    }

    /**
     * 拦截文本模糊查询
     */
    public String getInterceptionTextFuzzy() {
        return this.interceptionTextFuzzy;
    }

    public void setInterceptionTextFuzzy(String interceptionTextFuzzy) {
        this.interceptionTextFuzzy = interceptionTextFuzzy;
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
