package com.aba1.entity.po;

import java.io.Serializable;


/**
 * 基础配置表
 */
public class BaseConfig implements Serializable {


    /**
     * 配置ID
     */
    private Long id;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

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

    public String getConfigValue() {
        return this.configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    @Override
    public String toString() {
        return "配置ID:" + (id == null ? "空" : id) + "，配置键:" + (configKey == null ? "空" : configKey) + "，配置值:" + (configValue == null ? "空" : configValue);
    }
}
