package com.aba1.service.impl;

import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.function.QualityFactorFunction;
import com.aba1.function.ValidLikeFunction;
import com.aba1.redis.RedisUtils;
import com.aba1.service.*;
import com.alibaba.qlexpress4.Express4Runner;
import com.alibaba.qlexpress4.QLOptions;
import com.alibaba.qlexpress4.QLResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 规则服务实现类
 */
@Service("ruleService")
@Slf4j
public class RuleServiceImpl implements RuleService {

    static final String COMMENT_HEAT_EXPRESS = "评论热度计算公式";

    static final String TOPIC_HEAT_EXPRESS = "帖子热度计算公式";


    //函数注入
    @Resource
    private ValidLikeFunction validLikeFunction;

    @Resource
    private QualityFactorFunction qualityFactorFunction;

    @Resource
    private Express4Runner expressRunner;

    @Resource
    private BaseConfigService baseConfigService;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private UserActionStatisticService userActionStatisticService;

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private CommentInfoService commentInfoService;

    @Resource
    private UserActionService userActionService;

    @PostConstruct
    public void init() throws Exception {
        // todo 敏感词还未完成
//        expressRunner.addFunction("敏感度", new SensitivityFunction());
        // 函数放置位置：在执行表达式之前添加函数
        expressRunner.addFunction("质量因子", qualityFactorFunction);
        expressRunner.addFunction("有效点赞量", validLikeFunction);
        log.info("规则引擎初始化完成");
    }


    @Override
    public double getPostHeat(PostInfo postInfo) {
        Map<String, Object> context = new HashMap<>();

        // 帖子热度计算元素
        context.put("postId", String.valueOf(postInfo.getPostId()));
        context.put("@总点赞量", postInfo.getLikeCount() != null ? postInfo.getLikeCount() : 0);
        context.put("@新点赞量", getNewLikeCount(postInfo.getPostId())); // 24小时内点赞量
        context.put("@历史点赞量", getHistoricalLikeCount(postInfo.getPostId())); // 24小时前点赞量
        context.put("@评论量", postInfo.getCommentCount() != null ? postInfo.getCommentCount() : 0);
        context.put("@收藏量", postInfo.getCollectCount() != null ? postInfo.getCollectCount() : 0);
        context.put("@时间衰减", getTimeDecay(postInfo.getPostTime())); // 帖子发布到当前的小时数
        
        // 获取帖子热度计算公式
        String express = baseConfigService.getBaseConfigByConfigKey(TOPIC_HEAT_EXPRESS).getConfigValue();
        express = express.replace("#", "");
        // 执行表达式
        QLResult qLResult = expressRunner.execute(express, context, QLOptions.DEFAULT_OPTIONS);
        return (double) qLResult.getResult();
    }

    @Override
    public double getCommentHeat(CommentInfo commentInfo) {
        Map<String, Object> context = new HashMap<>();

        // 评论热度计算元素
        context.put("content", commentInfo.getContent());
        context.put("@点赞量", commentInfo.getLikeCount() != null ? commentInfo.getLikeCount() : 0);
        context.put("@新点赞量", getCommentNewLikeCount(commentInfo.getCommentId())); // 24小时内点赞量
        context.put("@历史点赞量", getCommentHistoricalLikeCount(commentInfo.getCommentId())); // 24小时前点赞量
        context.put("@回复量", getReplyCount(commentInfo.getCommentId())); // 该评论的所有回复量
        context.put("isAuthorLike", isAuthorLike(commentInfo)); // 是否作者点赞

        // 获取评论热度计算公式
        String express = baseConfigService.getBaseConfigByConfigKey(COMMENT_HEAT_EXPRESS).getConfigValue();
        express = express.replace("#", "");
        // 执行表达式
        QLResult qLResult = expressRunner.execute(express, context, QLOptions.DEFAULT_OPTIONS);
        return (double) qLResult.getResult();
    }

    /**
     * 获取帖子24小时内点赞量
     */
    private int getNewLikeCount(Integer postId) {
        try {
            // 获取当前日期
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
            String currentDate = dateFormat.format(new Date());

            // 从Redis获取24小时内（1天周期）的帖子点赞量
            Integer count = userActionStatisticService.getTotalActionCount(
                    UserActionTypeEnum.POST_LIKE, 1, currentDate);

            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("获取帖子24小时内点赞量失败, postId: {}", postId, e);
            return 0;
        }
    }

    /**
     * 获取帖子历史点赞量（24小时前）
     */
    private int getHistoricalLikeCount(Integer postId) {
        try {
            // 从数据库获取帖子的总点赞量
            PostInfo postInfo = postInfoService.getPostInfoByPostId(postId);
            if (postInfo == null || postInfo.getLikeCount() == null) {
                return 0;
            }

            int totalLikeCount = postInfo.getLikeCount();
            int newLikeCount = getNewLikeCount(postId);

            // 历史点赞量 = 总点赞量 - 24小时内点赞量
            int historicalLikeCount = totalLikeCount - newLikeCount;

            // 确保历史点赞量不为负数
            return Math.max(historicalLikeCount, 0);
        } catch (Exception e) {
            log.error("获取帖子历史点赞量失败, postId: {}", postId, e);
            return 0;
        }
    }

    /**
     * 获取评论24小时内点赞量
     */
    private int getCommentNewLikeCount(Integer commentId) {
        try {
            // 获取当前日期
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
            String currentDate = dateFormat.format(new Date());

            // 从Redis获取24小时内（1天周期）的评论点赞量
            Integer count = userActionStatisticService.getTotalActionCount(
                    UserActionTypeEnum.COMMENT_LIKE, 1, currentDate);

            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("获取评论24小时内点赞量失败, commentId: {}", commentId, e);
            return 0;
        }
    }

    /**
     * 获取评论历史点赞量（24小时前）
     */
    private int getCommentHistoricalLikeCount(Integer commentId) {
        try {
            // 从数据库获取评论的总点赞量
            CommentInfo commentInfo = commentInfoService.getCommentInfoByCommentId(commentId);
            if (commentInfo == null || commentInfo.getLikeCount() == null) {
                return 0;
            }

            int totalLikeCount = commentInfo.getLikeCount();
            int newLikeCount = getCommentNewLikeCount(commentId);

            // 历史点赞量 = 总点赞量 - 24小时内点赞量
            int historicalLikeCount = totalLikeCount - newLikeCount;

            // 确保历史点赞量不为负数
            return Math.max(historicalLikeCount, 0);
        } catch (Exception e) {
            log.error("获取评论历史点赞量失败, commentId: {}", commentId, e);
            return 0;
        }
    }

    /**
     * 获取评论回复量
     */
    private int getReplyCount(Integer commentId) {
        try {
            // 查询该评论的所有回复数量
            CommentInfoQuery query = new CommentInfoQuery();
            query.setParentId(commentId); // 设置父评论ID

            // 获取回复数量
            Integer replyCount = commentInfoService.findCountByParam(query);

            return replyCount != null ? replyCount : 0;
        } catch (Exception e) {
            log.error("获取评论回复量失败, commentId: {}", commentId, e);
            return 0;
        }
    }

    /**
     * 判断是否作者点赞
     */
    private boolean isAuthorLike(CommentInfo commentInfo) {
        try {
            if (commentInfo == null || commentInfo.getPostUserId() == null) {
                return false;
            }

            // 查询帖子作者是否点赞了该评论
            UserActionQuery query = new UserActionQuery();
            query.setPostId(String.valueOf(commentInfo.getPostId()));
            query.setCommentId(commentInfo.getCommentId());
            query.setActionType(UserActionTypeEnum.COMMENT_LIKE.getType());
            query.setUserId(String.valueOf(commentInfo.getPostUserId())); // 帖子作者ID

            // 查询用户行为记录
            List<UserAction> userActions = userActionService.findListByParam(query);

            // 如果存在记录，说明作者点赞了该评论
            return userActions != null && !userActions.isEmpty();
        } catch (Exception e) {
            log.error("判断是否作者点赞失败, commentId: {}", commentInfo != null ? commentInfo.getCommentId() : "null", e);
            return false;
        }
    }

    /**
     * 计算时间衰减（帖子发布到当前的小时数）
     */
    private long getTimeDecay(java.util.Date postTime) {
        if (postTime == null) {
            return 0;
        }
        long hours = (System.currentTimeMillis() - postTime.getTime()) / (1000 * 60 * 60);
        return Math.max(hours, 0);
    }
}
