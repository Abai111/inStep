package com.aba1.task;

import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.service.CommentInfoService;
import com.aba1.service.PostInfoService;
import com.aba1.service.RuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 热度计算定时任务
 * 每小时计算一次帖子和评论的热度
 */
@Component
@Slf4j
public class HeatCalculationTask {

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private CommentInfoService commentInfoService;

    @Resource
    private RuleService ruleService;

    /**
     * 每小时执行一次热度计算
     */
    @Scheduled(cron = "0 0 0/1 * * ? ")
    public void calculateHeat() {
        log.info("开始执行热度计算定时任务");

        try {
            // 计算帖子热度
            calculatePostHeat();

            // 计算评论热度
            calculateCommentHeat();

            log.info("热度计算定时任务执行完成");
        } catch (Exception e) {
            log.error("热度计算定时任务执行失败", e);
        }
    }

    /**
     * 计算所有帖子的热度
     */
    private void calculatePostHeat() {
        try {
            // 查询所有需要计算热度的帖子
            PostInfoQuery query = new PostInfoQuery();
            // 可以根据需要添加查询条件，比如只计算最近30天的帖子
            List<PostInfo> postList = postInfoService.findListByParam(query);

            log.info("开始计算{}个帖子的热度", postList.size());

            int successCount = 0;
            for (PostInfo postInfo : postList) {
                try {
                    // 计算帖子热度
                    double heat = ruleService.getPostHeat(postInfo);

                    // 更新帖子热度
                    PostInfo updateBean = new PostInfo();
                    updateBean.setHeat(BigDecimal.valueOf(heat));
                    postInfoService.updatePostInfoByPostId(updateBean, postInfo.getPostId());

                    successCount++;

                    // 每处理100个帖子记录一次日志
                    if (successCount % 100 == 0) {
                        log.info("已处理{}个帖子热度计算", successCount);
                    }
                } catch (Exception e) {
                    log.error("计算帖子热度失败，帖子ID: {}", postInfo.getPostId(), e);
                }
            }

            log.info("帖子热度计算完成，成功处理{}个帖子", successCount);
        } catch (Exception e) {
            log.error("帖子热度计算任务执行失败", e);
        }
    }

    /**
     * 计算所有评论的热度
     */
    private void calculateCommentHeat() {
        try {
            // 查询所有需要计算热度的评论
            CommentInfoQuery query = new CommentInfoQuery();
            // 可以根据需要添加查询条件，比如只计算最近30天的评论
            List<CommentInfo> commentList = commentInfoService.findListByParam(query);

            log.info("开始计算{}个评论的热度", commentList.size());

            int successCount = 0;
            for (CommentInfo commentInfo : commentList) {
                try {
                    // 计算评论热度
                    double heat = ruleService.getCommentHeat(commentInfo);

                    // 更新评论热度
                    CommentInfo updateBean = new CommentInfo();
                    updateBean.setHeat(BigDecimal.valueOf(heat));
                    commentInfoService.updateCommentInfoByCommentId(updateBean, commentInfo.getCommentId());

                    successCount++;

                    // 每处理1000个评论记录一次日志
                    if (successCount % 1000 == 0) {
                        log.info("已处理{}个评论热度计算", successCount);
                    }
                } catch (Exception e) {
                    log.error("计算评论热度失败，评论ID: {}", commentInfo.getCommentId(), e);
                }
            }

            log.info("评论热度计算完成，成功处理{}个评论", successCount);
        } catch (Exception e) {
            log.error("评论热度计算任务执行失败", e);
        }
    }
}