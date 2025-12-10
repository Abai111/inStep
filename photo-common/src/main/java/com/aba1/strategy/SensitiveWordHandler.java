package com.aba1.strategy;

import com.aba1.entity.dto.SensitiveCheckResult;

/**
 * 敏感词处理策略接口
 */
public interface SensitiveWordHandler {

    /**
     * 处理敏感词检查结果
     *
     * @param result         检查结果
     * @param originalObject 原始对象
     * @return 处理后的对象
     */
    Object handle(SensitiveCheckResult result, Object originalObject);

    /**
     * 获取处理器类型
     */
    String getType();
}
