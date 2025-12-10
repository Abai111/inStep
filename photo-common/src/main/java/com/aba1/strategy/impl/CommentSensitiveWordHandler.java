package com.aba1.strategy.impl;

import com.aba1.entity.dto.SensitiveCheckResult;
import com.aba1.entity.enums.ContentTypeEnum;
import com.aba1.strategy.SensitiveWordHandler;
import org.springframework.stereotype.Component;

/**
 * 评论敏感词处理器
 */
@Component
public class CommentSensitiveWordHandler implements SensitiveWordHandler {

    @Override
    public Object handle(SensitiveCheckResult result, Object originalObject) {
        // 处理评论的敏感词逻辑
        return originalObject;
    }

    @Override
    public String getType() {
        return ContentTypeEnum.COMMENT.getType();
    }
}
