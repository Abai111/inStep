package com.aba1.function;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.po.PostInfo;
import com.aba1.redis.RedisUtils;
import com.aba1.service.PostInfoService;
import com.alibaba.qlexpress4.runtime.Parameters;
import com.alibaba.qlexpress4.runtime.QContext;
import com.alibaba.qlexpress4.runtime.function.CustomFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 有效点赞量函数
 * 24小时内新点赞×1.5+7日内点赞×1+历史点赞×0.5
 */
@Component
@Slf4j
public class ValidLikeFunction implements CustomFunction {

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private AppConfig appConfig;

    @Resource
    private PostInfoService postInfoService;

    @Override
    public Object call(QContext qContext, Parameters parameters) throws Throwable {
        // 获取帖子ID
        String postId = (String) qContext.newScope().getSymbol("postId").get();

        if (postId == null) {
            return 0.0;
        }

        // 获取24小时内点赞量
        double newLikes24h = getLikeCountByPeriod(postId, 1);

        // 获取7日内点赞量（排除24小时内的）
        double likes7d = getLikeCountByPeriod(postId, 7) - newLikes24h;

        // 获取历史点赞量（从帖子发布到7天前）
        double totalLikes = getTotalLikeCount(postId);
        double historicalLikes = totalLikes - newLikes24h - likes7d;

        // 计算有效点赞量：24小时内×1.5 + 7日内×1 + 历史×0.5
        return newLikes24h * 1.5 + likes7d * 1.0 + historicalLikes * 0.5;
    }

    /**
     * 获取指定周期内的点赞量
     *
     * @param postId 帖子ID
     * @param period 周期（天）
     * @return 点赞量
     */
    private double getLikeCountByPeriod(String postId, int period) {
        String key = Constants.REDIS_KEY_PREFIX + "stat:user_action:post_like:" + period + "d:" + getDateKey(period) + ":post:" + postId;
        Object value = redisUtils.get(key);
        return value != null ? Double.parseDouble(value.toString()) : 0.0;
    }

    /**
     * 获取总点赞量
     *
     * @param postId 帖子ID
     * @return 总点赞量
     */
    private double getTotalLikeCount(String postId) {
        try {
            // 从数据库获取帖子信息
            PostInfo postInfo = postInfoService.getPostInfoByPostId(Integer.valueOf(postId));
            if (postInfo == null || postInfo.getLikeCount() == null) {
                return 0.0;
            }
            return postInfo.getLikeCount().doubleValue();
        } catch (Exception e) {
            log.error("获取帖子总点赞量失败, postId: {}", postId, e);
            return 0.0;
        }
    }

    /**
     * 生成日期key
     *
     * @param period 周期
     * @return 日期key
     */
    private String getDateKey(int period) {
        // 简化实现，实际应该基于帖子创建时间
        return new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
    }
}
