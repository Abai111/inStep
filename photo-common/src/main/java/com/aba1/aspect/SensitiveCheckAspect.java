package com.aba1.aspect;

import com.aba1.annotation.SensitiveCheck;
import com.aba1.entity.dto.SensitiveCheckResult;
import com.aba1.entity.enums.ContentTypeEnum;
import com.aba1.exception.BusinessException;
import com.aba1.service.SensitiveWordCheckService;
import com.aba1.service.impl.SystemNotificationHelper;
import com.aba1.strategy.SensitiveWordHandler;
import com.aba1.strategy.SensitiveWordHandlerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 敏感词校验切面
 */
@Aspect
@Component
public class SensitiveCheckAspect {

    private static final Logger logger = LoggerFactory.getLogger(SensitiveCheckAspect.class);

    @Resource
    private SensitiveWordCheckService sensitiveWordCheckService;

    @Resource
    private SensitiveWordHandlerFactory handlerFactory;

    @Resource
    private SystemNotificationHelper systemNotificationHelper;

    @Around("@annotation(com.aba1.annotation.SensitiveCheck)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        SensitiveCheck annotation = method.getAnnotation(SensitiveCheck.class);

        if (annotation == null) {
            return joinPoint.proceed();
        }

        ContentTypeEnum contentType = annotation.value();
        String[] fields = annotation.fields();

        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return joinPoint.proceed();
        }

        // 获取第一个参数作为检查对象
        Object targetObject = args[0];
        if (targetObject == null) {
            return joinPoint.proceed();
        }

        // 检查敏感词
        SensitiveCheckResult overallResult = new SensitiveCheckResult();
        overallResult.setPassed(true);
        overallResult.setMaxLevel(0);

        try {
            // 如果指定了字段，检查这些字段
            if (fields.length > 0) {
                for (String fieldName : fields) {
                    String fieldValue = getFieldValue(targetObject, fieldName);
                    if (fieldValue != null && !fieldValue.trim().isEmpty()) {
                        SensitiveCheckResult result = sensitiveWordCheckService.checkText(fieldValue);
                        mergeResult(overallResult, result);

                        // 如果是2级替换，更新字段值
                        if (result.getMaxLevel() == 2 && result.getProcessedText() != null) {
                            setFieldValue(targetObject, fieldName, result.getProcessedText());
                        }
                    }
                }
            } else {
                // 如果没有指定字段，尝试检查常见字段
                String[] defaultFields = {"content", "text", "description", "title"};
                for (String fieldName : defaultFields) {
                    try {
                        String fieldValue = getFieldValue(targetObject, fieldName);
                        if (fieldValue != null && !fieldValue.trim().isEmpty()) {
                            SensitiveCheckResult result = sensitiveWordCheckService.checkText(fieldValue);
                            mergeResult(overallResult, result);

                            // 如果是2级替换，更新字段值
                            if (result.getMaxLevel() == 2 && result.getProcessedText() != null) {
                                setFieldValue(targetObject, fieldName, result.getProcessedText());
                            }
                        }
                    } catch (Exception e) {
                        // 字段不存在时忽略
                    }
                }
            }

            // 记录拦截信息
            if (!overallResult.getDetectedWords().isEmpty()) {
                Long contentId = getContentId(targetObject);
                String detectedWords = String.join(", ", overallResult.getDetectedWords());

                // 记录拦截
                sensitiveWordCheckService.recordInterception(
                        contentType.getType(),
                        contentId,
                        detectedWords,
                        getOriginalText(targetObject, fields)
                );

                // 增加敏感词拦截次数
                for (String word : overallResult.getDetectedWords()) {
                    sensitiveWordCheckService.incrementInterceptionCount(word);
                }

                // 只在1级和2级时发送系统消息通知（3级会直接禁止发布，前端有错误提示，无需通知）
                if (overallResult.getMaxLevel() < 3) {
                    Integer userId = getUserId(targetObject);
                    if (userId != null) {
                        systemNotificationHelper.sendSensitiveWordWarning(userId);
                    }
                }

                logger.info("检测到敏感词 [{}] 在 {} 中, 级别: {}",
                        detectedWords, contentType.getDesc(), overallResult.getMaxLevel());
            }

            // 根据最高级别处理
            if (overallResult.getMaxLevel() >= 3) {
                // 3级禁止发布
                throw new BusinessException(overallResult.getMessage());
            } else if (overallResult.getMaxLevel() == 1) {
                // 1级警告，记录日志但允许发布
                logger.warn("内容包含1级敏感词: {}", overallResult.getDetectedWords());
            }

            // 调用策略处理器
            SensitiveWordHandler handler = handlerFactory.getHandler(contentType.getType());
            handler.handle(overallResult, targetObject);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("敏感词检查失败", e);
        }

        // 继续执行原方法
        return joinPoint.proceed();
    }

    /**
     * 合并检查结果
     */
    private void mergeResult(SensitiveCheckResult overall, SensitiveCheckResult current) {
        if (current.getMaxLevel() > overall.getMaxLevel()) {
            overall.setMaxLevel(current.getMaxLevel());
            overall.setMessage(current.getMessage());
        }
        overall.getDetectedWords().addAll(current.getDetectedWords());
        if (!current.isPassed()) {
            overall.setPassed(false);
        }
    }

    /**
     * 获取字段值
     */
    private String getFieldValue(Object obj, String fieldName) throws Exception {
        Class<?> clazz = obj.getClass();
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(obj);
        return value != null ? value.toString() : null;
    }

    /**
     * 设置字段值
     */
    private void setFieldValue(Object obj, String fieldName, String value) throws Exception {
        Class<?> clazz = obj.getClass();
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    /**
     * 获取内容ID
     */
    private Long getContentId(Object obj) {
        try {
            // 尝试获取常见的ID字段
            String[] idFields = {"id", "postId", "commentId", "wantedId"};
            for (String fieldName : idFields) {
                try {
                    Class<?> clazz = obj.getClass();
                    Field field = clazz.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    if (value instanceof Long) {
                        return (Long) value;
                    }
                } catch (Exception e) {
                    // 继续尝试下一个字段
                }
            }
        } catch (Exception e) {
            logger.warn("无法获取内容ID", e);
        }
        return null;
    }

    /**
     * 获取用户ID
     */
    private Integer getUserId(Object obj) {
        try {
            Class<?> clazz = obj.getClass();
            Field field = clazz.getDeclaredField("userId");
            field.setAccessible(true);
            Object value = field.get(obj);
            if (value instanceof Integer) {
                return (Integer) value;
            } else if (value instanceof Long) {
                return ((Long) value).intValue();
            }
        } catch (Exception e) {
            logger.warn("无法获取用户ID", e);
        }
        return null;
    }

    /**
     * 获取原始文本
     */
    private String getOriginalText(Object obj, String[] fields) {
        StringBuilder text = new StringBuilder();
        try {
            if (fields.length > 0) {
                for (String fieldName : fields) {
                    try {
                        String value = getFieldValue(obj, fieldName);
                        if (value != null) {
                            text.append(value).append(" ");
                        }
                    } catch (Exception e) {
                        // 忽略
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("获取原始文本失败", e);
        }
        return text.toString().trim();
    }
}
