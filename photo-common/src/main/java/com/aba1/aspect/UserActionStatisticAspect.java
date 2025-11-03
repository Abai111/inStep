package com.aba1.aspect;

import com.aba1.annotation.UserActionStatistic;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.redis.RedisUtils;
import com.aba1.service.CommentInfoService;
import com.aba1.service.PostInfoService;
import com.aba1.service.UserActionService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 用户行为统计切面
 * 用于记录用户行为到Redis，支持一天和七天统计周期
 */
@Aspect
@Component
public class UserActionStatisticAspect {

    private static final Logger logger = LoggerFactory.getLogger(UserActionStatisticAspect.class);

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private UserActionService userActionService;

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private CommentInfoService commentInfoService;

    /**
     * 切点定义：拦截带有@UserActionStatistic注解的方法
     */
    @Pointcut("@annotation(com.aba1.annotation.UserActionStatistic)")
    public void userActionStatisticPointcut() {
    }

    /**
     * 环绕通知：处理用户行为统计
     */
    @Around("userActionStatisticPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名和注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        UserActionStatistic annotation = method.getAnnotation(UserActionStatistic.class);

        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        UserAction userAction = null;

        // 查找UserAction参数
        for (Object arg : args) {
            if (arg instanceof UserAction) {
                userAction = (UserAction) arg;
                break;
            }
        }

        if (userAction == null) {
            logger.warn("UserActionStatisticAspect: 未找到UserAction参数，跳过统计");
            return joinPoint.proceed();
        }

        // 在执行saveAction方法之前，查询数据库中是否已存在记录
        boolean isAddOperation = isAddOperationBeforeSave(userAction);

        // 执行原方法
        Object result = joinPoint.proceed();

        try {
            // 处理统计逻辑
            processUserActionStatistic(userAction, annotation, isAddOperation);
        } catch (Exception e) {
            logger.error("UserActionStatisticAspect: 处理用户行为统计异常", e);
        }

        return result;
    }

    /**
     * 处理用户行为统计逻辑
     */
    private void processUserActionStatistic(UserAction userAction, UserActionStatistic annotation, boolean isAddOperation) {
        // 获取用户行为类型
        UserActionTypeEnum actionTypeEnum = UserActionTypeEnum.getByType(userAction.getActionType());
        if (actionTypeEnum == null) {
            logger.warn("UserActionStatisticAspect: 未知的用户行为类型: {}", userAction.getActionType());
            return;
        }

        // 处理各个统计周期
        for (int period : annotation.periods()) {
            // 生成统计key
            String statKey = generateStatKey(userAction, actionTypeEnum, period);

            if (isAddOperation) {
                // 新增统计
                incrementStatistic(statKey, userAction.getUserId(), period);
            } else {
                // 取消统计
                decrementStatistic(statKey, userAction.getUserId(), period);
            }
        }
    }

    /**
     * 在执行saveAction方法之前判断操作类型
     * 根据数据库中是否已存在记录来判断是新增还是取消操作
     */
    private boolean isAddOperationBeforeSave(UserAction userAction) {
        // 查询数据库中是否已存在相同的用户行为记录
        UserActionQuery query = new UserActionQuery();
        query.setPostId(userAction.getPostId());
        query.setCommentId(userAction.getCommentId() == null ? 0 : userAction.getCommentId());
        query.setActionType(userAction.getActionType());
        query.setUserId(userAction.getUserId());

        List<UserAction> existingActions = userActionService.findListByParam(query);

        // 如果数据库中不存在记录，说明是新增操作
        // 如果数据库中已存在记录，说明是取消操作
        return existingActions.isEmpty();
    }

    /**
     * 判断是否为新增操作（保留原有方法，但不再使用）
     */
    private boolean isAddOperation(UserAction userAction, UserActionTypeEnum actionTypeEnum) {
        // 这个方法不再使用，保留作为参考
        return isAddOperationBeforeSave(userAction);
    }

    /**
     * 生成统计key
     */
    private String generateStatKey(UserAction userAction, UserActionTypeEnum actionTypeEnum, int period) {
        // 获取帖子创建时间作为统计周期的基准时间
        Date baseDate = getBaseDate(userAction, actionTypeEnum);
        String dateKey = getDateKey(period, baseDate);

        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append(Constants.REDIS_KEY_PREFIX)
                .append("stat:user_action:")
                .append(actionTypeEnum.name().toLowerCase())
                .append(":")
                .append(period)
                .append("d:")
                .append(dateKey);

        // 根据统计类型添加维度
        switch (actionTypeEnum) {
            case POST_LIKE:
            case POST_COLLECT:
                keyBuilder.append(":post:").append(userAction.getPostId());
                break;
            case COMMENT_LIKE:
            case COMMENT_HATE:
                keyBuilder.append(":comment:").append(userAction.getCommentId());
                break;
            default:
                keyBuilder.append(":user:").append(userAction.getUserId());
        }

        return keyBuilder.toString();
    }

    /**
     * 获取基准日期
     * 对于帖子相关操作，使用帖子创建时间；对于评论相关操作，使用评论创建时间；其他使用当前时间
     */
    private Date getBaseDate(UserAction userAction, UserActionTypeEnum actionTypeEnum) {
        try {
            switch (actionTypeEnum) {
                case POST_LIKE:
                case POST_COLLECT:
                    // 获取帖子创建时间
                    if (userAction.getPostId() != null) {
                        PostInfo postInfo = postInfoService.getPostInfoByPostId(Integer.parseInt(userAction.getPostId()));
                        if (postInfo != null && postInfo.getPostTime() != null) {
                            return postInfo.getPostTime();
                        }
                    }
                    break;
                case COMMENT_LIKE:
                case COMMENT_HATE:
                    // 获取评论创建时间
                    if (userAction.getCommentId() != null && userAction.getCommentId() > 0) {
                        CommentInfo commentInfo = commentInfoService.getCommentInfoByCommentId(userAction.getCommentId());
                        if (commentInfo != null && commentInfo.getPostTime() != null) {
                            return commentInfo.getPostTime();
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            logger.warn("获取基准日期失败，使用当前时间: {}", e.getMessage());
        }

        // 默认使用当前时间
        return new Date();
    }

    /**
     * 获取日期key
     */
    private String getDateKey(int period, Date baseDate) {
        SimpleDateFormat sdf;
        if (period == 1) {
            // 按天统计
            sdf = new SimpleDateFormat("yyyyMMdd");
        } else {
            // 按周统计（简化处理，按天累计）
            sdf = new SimpleDateFormat("yyyyMMdd");
        }
        return sdf.format(baseDate);
    }

    /**
     * 增加统计计数
     */
    private void incrementStatistic(String key, String userId, int period) {
        // 使用Redis的ZSET来统计，member为用户ID，score为操作次数
        redisUtils.zaddCount(key, userId);

        // 设置过期时间（基于统计周期）
        setExpireTime(key, period);

        logger.debug("UserActionStatisticAspect: 增加统计 key={}, userId={}", key, userId);
    }

    /**
     * 设置过期时间
     * 基于统计周期和基准时间计算过期时间
     */
    private void setExpireTime(String key, int period) {
        // 解析key中的日期信息
        String[] keyParts = key.split(":");
        if (keyParts.length >= 5) {
            String dateKey = keyParts[4]; // 格式如：20241201
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                Date baseDate = sdf.parse(dateKey);

                // 计算统计周期的结束时间
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(baseDate);
                calendar.add(Calendar.DAY_OF_YEAR, period);
                Date periodEndDate = calendar.getTime();

                // 计算剩余过期时间（秒）
                long currentTime = System.currentTimeMillis();
                long expireTimeSeconds = (periodEndDate.getTime() - currentTime) / 1000;

                // 如果过期时间大于0，则设置过期时间
                if (expireTimeSeconds > 0) {
                    redisUtils.expire(key, expireTimeSeconds);
                } else {
                    // 如果已经过期，则删除key
                    redisUtils.delete(key);
                }

                logger.debug("UserActionStatisticAspect: 设置过期时间 key={}, period={}d, expireTime={}s", key, period, expireTimeSeconds);

            } catch (Exception e) {
                logger.warn("解析日期key失败，使用默认过期时间: {}", e.getMessage());
                // 使用默认过期时间
                long expireTime = period * Constants.REDIS_KEY_EXPIRES_DAY;
                redisUtils.expire(key, expireTime);
            }
        } else {
            // 使用默认过期时间
            long expireTime = period * Constants.REDIS_KEY_EXPIRES_DAY;
            redisUtils.expire(key, expireTime);
        }
    }

    /**
     * 减少统计计数
     */
    private void decrementStatistic(String key, String userId, int period) {
        // 使用Redis的ZSET减少计数
        Double currentScore = redisUtils.getRedisTemplate().opsForZSet().score(key, userId);
        if (currentScore != null && currentScore > 1) {
            // 如果计数大于1，则减1
            redisUtils.getRedisTemplate().opsForZSet().incrementScore(key, userId, -1);
        } else {
            // 如果计数为1或不存在，则移除
            redisUtils.getRedisTemplate().opsForZSet().remove(key, userId);
        }

        logger.debug("UserActionStatisticAspect: 减少统计 key={}, userId={}", key, userId);
    }

    /**
     * 获取RedisTemplate（需要添加getter方法）
     */
    public RedisUtils getRedisUtils() {
        return redisUtils;
    }
}