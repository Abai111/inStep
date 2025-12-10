package com.aba1.entity.query;


/**
 * 敏感词表参数
 */
public class SensitiveWordsQuery extends BaseParam {


    /**
     * 敏感词ID
     */
    private Long id;

    /**
     * 敏感词
     */
    private String word;

    private String wordFuzzy;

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

    private String sensitiveWordsStatusFuzzy;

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

    public String getWordFuzzy() {
        return this.wordFuzzy;
    }

    public void setWordFuzzy(String wordFuzzy) {
        this.wordFuzzy = wordFuzzy;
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

    public String getSensitiveWordsStatusFuzzy() {
        return this.sensitiveWordsStatusFuzzy;
    }

    public void setSensitiveWordsStatusFuzzy(String sensitiveWordsStatusFuzzy) {
        this.sensitiveWordsStatusFuzzy = sensitiveWordsStatusFuzzy;
    }

}
