package com.aba1.annotation;

import java.lang.annotation.*;

/**
 * 用户行为统计注解
 * 用于标记需要统计用户行为的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface UserActionStatistic {

    /**
     * 统计周期（天）
     * 支持多个统计周期，如1天和7天
     */
    int[] periods() default {1, 7};

    /**
     * 统计类型
     * 用于区分不同的统计维度
     */
    StatisticType type() default StatisticType.USER_ACTION;

    /**
     * 统计类型枚举
     */
    enum StatisticType {
        USER_ACTION,    // 用户行为统计
        POST_STAT,      // 帖子统计
        COMMENT_STAT    // 评论统计
    }
}