package com.aba1.sensitive;

import org.springframework.stereotype.Component;

@Component
public class ForbidTopicHandler implements SensitiveRuleHandler {
    @Override
    public void handle(SensitiveContext context) {
        throw new RuntimeException("内容包含敏感词，禁止发布！");
    }
}
