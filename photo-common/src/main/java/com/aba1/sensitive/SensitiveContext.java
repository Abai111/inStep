package com.aba1.sensitive;

import lombok.Data;

import java.util.Set;

/**
 * 敏感词上下文
 */
@Data
public class SensitiveContext {
    private Long userId;
    private String content;
    private Set<String> sensitiveWords;
    private int level;
}
