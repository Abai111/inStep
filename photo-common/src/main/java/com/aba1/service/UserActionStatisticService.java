package com.aba1.service;

import com.aba1.entity.enums.UserActionTypeEnum;

import java.util.List;
import java.util.Map;

/**
 * 用户行为统计服务
 * 用于查询Redis中的用户行为统计数据
 */
public interface UserActionStatisticService {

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
                                                       String targetId, String date);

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
                                      int period, String date);

    /**
     * 获取热门帖子/评论统计
     *
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param date       统计日期（格式：yyyyMMdd）
     * @param limit      返回数量限制
     * @return 热门目标ID列表（按操作次数降序）
     */
    public List<String> getHotTargets(UserActionTypeEnum actionType, int period,
                                      String date, int limit);

    /**
     * 获取指定日期的统计汇总
     *
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param date       统计日期（格式：yyyyMMdd）
     * @return 总操作次数
     */
    public Integer getTotalActionCount(UserActionTypeEnum actionType, int period, String date);

    /**
     * 获取最近N天的统计数据
     *
     * @param actionType 行为类型
     * @param period     统计周期（天）
     * @param days       最近天数
     * @return 按日期分组的统计数据
     */
    public Map<String, Integer> getRecentDaysStatistic(UserActionTypeEnum actionType,
                                                       int period, int days);

    /**
     * 生成统计key
     */
    String generateStatKey(UserActionTypeEnum actionType, int period,
                           String targetId, String date);

    /**
     * 生成用户统计key
     */
    String generateUserStatKey(UserActionTypeEnum actionType, int period,
                               String userId, String date);

    /**
     * 生成key模式
     */
    String generateKeyPattern(UserActionTypeEnum actionType, int period, String date);

    /**
     * 从key中提取目标ID
     */
    String extractTargetIdFromKey(String key, UserActionTypeEnum actionType);
}