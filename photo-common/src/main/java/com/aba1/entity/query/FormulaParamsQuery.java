package com.aba1.entity.query;


/**
 * 公式参数表参数
 */
public class FormulaParamsQuery extends BaseParam {


    /**
     * 参数ID
     */
    private Long id;

    /**
     * 参数值
     */
    private String paramKey;

    private String paramKeyFuzzy;

    /**
     * 参数含义
     */
    private String paramInfo;

    private String paramInfoFuzzy;

    /**
     * 参数类型
     */
    private String paramType;

    private String paramTypeFuzzy;

    /**
     * 计算类型
     */
    private String countType;

    private String countTypeFuzzy;

    /**
     * 参数个数
     */
    private Integer parameterCount;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getParamKey() {
        return this.paramKey;
    }

    public void setParamKey(String paramKey) {
        this.paramKey = paramKey;
    }

    public String getParamKeyFuzzy() {
        return this.paramKeyFuzzy;
    }

    public void setParamKeyFuzzy(String paramKeyFuzzy) {
        this.paramKeyFuzzy = paramKeyFuzzy;
    }

    public String getParamInfo() {
        return this.paramInfo;
    }

    public void setParamInfo(String paramInfo) {
        this.paramInfo = paramInfo;
    }

    public String getParamInfoFuzzy() {
        return this.paramInfoFuzzy;
    }

    public void setParamInfoFuzzy(String paramInfoFuzzy) {
        this.paramInfoFuzzy = paramInfoFuzzy;
    }

    public String getParamType() {
        return this.paramType;
    }

    public void setParamType(String paramType) {
        this.paramType = paramType;
    }

    public String getParamTypeFuzzy() {
        return this.paramTypeFuzzy;
    }

    public void setParamTypeFuzzy(String paramTypeFuzzy) {
        this.paramTypeFuzzy = paramTypeFuzzy;
    }

    public String getCountType() {
        return this.countType;
    }

    public void setCountType(String countType) {
        this.countType = countType;
    }

    public String getCountTypeFuzzy() {
        return this.countTypeFuzzy;
    }

    public void setCountTypeFuzzy(String countTypeFuzzy) {
        this.countTypeFuzzy = countTypeFuzzy;
    }

    public Integer getParameterCount() {
        return this.parameterCount;
    }

    public void setParameterCount(Integer parameterCount) {
        this.parameterCount = parameterCount;
    }

}
