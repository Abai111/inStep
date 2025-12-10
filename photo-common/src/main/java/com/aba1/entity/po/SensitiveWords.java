package com.aba1.entity.po;

import java.io.Serializable;


/**
 * 敏感词表
 */
public class SensitiveWords implements Serializable {


    /**
     * 敏感词ID
     */
    private Long id;

    /**
     * 敏感词
     */
    private String word;

    /**
     * 级别
     */
    private Integer level;

    /**
     * 拦截次数
     */
    private Integer interceptionQuantity;

    /**
     * 状态（0 生效，1 停用）
     */
    private String sensitiveWordsStatus;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWord() {
        return this.word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public Integer getLevel() {
        return this.level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getInterceptionQuantity() {
        return this.interceptionQuantity;
    }

    public void setInterceptionQuantity(Integer interceptionQuantity) {
        this.interceptionQuantity = interceptionQuantity;
    }

    public String getSensitiveWordsStatus() {
        return this.sensitiveWordsStatus;
    }

    public void setSensitiveWordsStatus(String sensitiveWordsStatus) {
        this.sensitiveWordsStatus = sensitiveWordsStatus;
    }

    @Override
    public String toString() {
        return "敏感词ID:" + (id == null ? "空" : id) + "，敏感词:" + (word == null ? "空" : word) + "，级别:" + (level == null ? "空" : level) + "，拦截次数:" + (interceptionQuantity == null ? "空" : interceptionQuantity) + "，状态（0 生效，1 停用）:" + (sensitiveWordsStatus == null ? "空" : sensitiveWordsStatus);
    }
}
