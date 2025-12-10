package com.aba1.service;

import com.aba1.entity.dto.SensitiveCheckResult;

/**
 * 敏感词检查服务
 */
public interface SensitiveWordCheckService {

    /**
     * 检查文本中的敏感词
     *
     * @param text 待检查的文本
     * @return 检查结果
     */
    SensitiveCheckResult checkText(String text);

    /**
     * 记录拦截信息
     *
     * @param contentType   内容类型
     * @param contentId     内容ID
     * @param detectedWords 检测到的敏感词
     * @param originalText  原始文本
     */
    void recordInterception(String contentType, Long contentId, String detectedWords, String originalText);

    /**
     * 增加敏感词拦截次数
     *
     * @param word 敏感词
     */
    void incrementInterceptionCount(String word);
}
