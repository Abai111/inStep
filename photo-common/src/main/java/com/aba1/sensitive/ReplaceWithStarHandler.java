package com.aba1.sensitive;

import org.springframework.stereotype.Component;

@Component
public class ReplaceWithStarHandler implements SensitiveRuleHandler {
    @Override
    public void handle(SensitiveContext context) {
        throw new RuntimeException("替换为*");
    }
}
