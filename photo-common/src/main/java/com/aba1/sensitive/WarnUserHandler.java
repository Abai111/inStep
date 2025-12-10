package com.aba1.sensitive;

import org.springframework.stereotype.Component;

@Component
public class WarnUserHandler implements SensitiveRuleHandler {
    @Override
    public void handle(SensitiveContext context) {
        throw new RuntimeException("警告用户！");
    }
}
