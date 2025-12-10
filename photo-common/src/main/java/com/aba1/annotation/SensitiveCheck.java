package com.aba1.annotation;

import com.aba1.entity.enums.ContentTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 敏感词校验注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SensitiveCheck {

    /**
     * 内容类型
     */
    ContentTypeEnum value();

    /**
     * 需要校验的字段名称数组（支持多个字段校验）
     */
    String[] fields() default {};
}
