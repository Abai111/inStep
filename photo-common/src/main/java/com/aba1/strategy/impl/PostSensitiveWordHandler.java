package com.aba1.strategy.impl;

import com.aba1.entity.dto.SensitiveCheckResult;
import com.aba1.entity.enums.ContentTypeEnum;
import com.aba1.strategy.SensitiveWordHandler;
import org.springframework.stereotype.Component;

/**
 * 帖子敏感词处理器
 */
@Component
public class PostSensitiveWordHandler implements SensitiveWordHandler {

    @Override
    public Object handle(SensitiveCheckResult result, Object originalObject) {
        // 处理帖子的敏感词逻辑
        // 这里可以根据具体的业务需求进行处理
        return originalObject;
    }

    @Override
    public String getType() {
        return ContentTypeEnum.POST.getType();
    }
}
