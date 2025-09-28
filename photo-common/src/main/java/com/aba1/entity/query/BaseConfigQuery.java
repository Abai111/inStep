package com.aba1.entity.query;


/**
 * 基础配置表参数
 */
public class BaseConfigQuery extends BaseParam {


    /**
     * 配置ID
     */
    private Long id;

    /**
     * 配置键
     */
    private String configKey;

    private String configKeyFuzzy;

    /**
     * 配置值
     */
    private String configValue;

    private String configValueFuzzy;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfigKey() {
        return this.configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigKeyFuzzy() {
        return this.configKeyFuzzy;
    }

    public void setConfigKeyFuzzy(String configKeyFuzzy) {
        this.configKeyFuzzy = configKeyFuzzy;
    }

    public String getConfigValue() {
        return this.configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    public String getConfigValueFuzzy() {
        return this.configValueFuzzy;
    }

    public void setConfigValueFuzzy(String configValueFuzzy) {
        this.configValueFuzzy = configValueFuzzy;
    }

}
