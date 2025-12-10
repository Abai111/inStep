package com.aba1.entity.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 敏感词检查结果
 */
public class SensitiveCheckResult implements Serializable {

    /**
     * 是否通过检查
     */
    private boolean passed;

    /**
     * 最高级别（1=警告，2=替换，3=禁止）
     */
    private Integer maxLevel;

    /**
     * 检测到的敏感词列表
     */
    private List<String> detectedWords;

    /**
     * 处理后的文本（替换*后）
     */
    private String processedText;

    /**
     * 提示信息
     */
    private String message;

    public SensitiveCheckResult() {
        this.passed = true;
        this.maxLevel = 0;
        this.detectedWords = new ArrayList<>();
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public Integer getMaxLevel() {
        return maxLevel;
    }

    public void setMaxLevel(Integer maxLevel) {
        this.maxLevel = maxLevel;
    }

    public List<String> getDetectedWords() {
        return detectedWords;
    }

    public void setDetectedWords(List<String> detectedWords) {
        this.detectedWords = detectedWords;
    }

    public String getProcessedText() {
        return processedText;
    }

    public void setProcessedText(String processedText) {
        this.processedText = processedText;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
