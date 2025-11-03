package com.aba1.service.impl;


import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.redis.RedisUtils;
import com.aba1.service.UserActionStatisticService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 用户行为统计服务实现类
 */
@Service("userActionStatisticService")
public class UserActionStatisticServiceImpl implements UserActionStatisticService {
    @Resource
    private RedisUtils redisUtils;

    /**
     * 获取指定时间段内的用户行为统计
     *
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param targetId   目标ID（帖子ID、评论ID或用户ID）
     * @param date       统计日期（格式：yyyyMMdd）
     * @return 统计结果Map，key为用户ID，value为操作次数
     */
    public Map<String, Integer> getUserActionStatistic(UserActionTypeEnum actionType, int period,
                                                       String targetId, String date) {
        String statKey = generateStatKey(actionType, period, targetId, date);

        // 获取ZSET中的所有成员和分数
        Set<String> userIds = redisUtils.getRedisTemplate().opsForZSet().range(statKey, 0, -1);
        Map<String, Integer> result = new HashMap<>();

        if (userIds != null) {
            for (String userId : userIds) {
                Double score = redisUtils.getRedisTemplate().opsForZSet().score(statKey, userId);
                if (score != null) {
                    result.put(userId, score.intValue());
                }
            }
        }

        return result;
    }

    /**
     * 获取指定用户的行为统计
     *
     * @param userId     用户ID
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param date       统计日期（格式：yyyyMMdd）
     * @return 该用户的操作次数
     */
    public Integer getUserActionCount(String userId, UserActionTypeEnum actionType,
                                      int period, String date) {
        String statKey = generateUserStatKey(actionType, period, userId, date);

        Double score = redisUtils.getRedisTemplate().opsForZSet().score(statKey, userId);
        return score != null ? score.intValue() : 0;
    }


    /**
     * 获取指定日期的统计汇总
     *
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param date       统计日期（格式：yyyyMMdd）
     * @return 总操作次数
     */
    public Integer getTotalActionCount(UserActionTypeEnum actionType, int period, String date) {
        String keyPattern = generateKeyPattern(actionType, period, date);
        Set<String> keys = redisUtils.getByKeyPrefix(keyPattern);

        int totalCount = 0;
        for (String key : keys) {
            Long count = redisUtils.getRedisTemplate().opsForZSet().zCard(key);
            if (count != null) {
                totalCount += count;
            }
        }

        return totalCount;
    }

    /**
     * 获取最近N天的统计数据
     *
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param days       最近天数
     * @return 按日期分组的统计数据
     */
    public Map<String, Integer> getRecentDaysStatistic(UserActionTypeEnum actionType,
                                                       int period, int days) {
        Map<String, Integer> result = new LinkedHashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        Calendar calendar = Calendar.getInstance();

        for (int i = 0; i < days; i++) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            String date = sdf.format(calendar.getTime());

            Integer count = getTotalActionCount(actionType, period, date);
            result.put(date, count);
        }

        return result;
    }

    /**
     * 生成统计key
     */
    public String generateStatKey(UserActionTypeEnum actionType, int period,
                                  String targetId, String date) {
        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append("photo:stat:user_action:")
                .append(actionType.name().toLowerCase())
                .append(":")
                .append(period)
                .append("d:")
                .append(date);

        // 根据统计类型添加维度
        switch (actionType) {
            case POST_LIKE:
            case POST_COLLECT:
                keyBuilder.append(":post:").append(targetId);
                break;
            case COMMENT_LIKE:
            case COMMENT_HATE:
                keyBuilder.append(":comment:").append(targetId);
                break;
            default:
                keyBuilder.append(":user:").append(targetId);
        }

        return keyBuilder.toString();
    }

    /**
     * 生成用户统计key
     */
    public String generateUserStatKey(UserActionTypeEnum actionType, int period,
                                      String userId, String date) {
        return generateStatKey(actionType, period, userId, date);
    }

    /**
     * 生成key模式
     */
    public String generateKeyPattern(UserActionTypeEnum actionType, int period, String date) {
        return "photo:stat:user_action:" + actionType.name().toLowerCase() +
                ":" + period + "d:" + date + ":*";
    }

    /**
     * 从key中提取目标ID
     */
    public String extractTargetIdFromKey(String key, UserActionTypeEnum actionType) {
        String[] parts = key.split(":");
        if (parts.length >= 7) {
            return parts[6]; // 目标ID在key的第7部分
        }
        return null;
    }
}
