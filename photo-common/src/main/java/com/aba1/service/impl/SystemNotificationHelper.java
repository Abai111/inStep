package com.aba1.service.impl;

import com.aba1.entity.enums.NotificationTypeEnum;
import com.aba1.entity.event.SystemNotificationEvent;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.SystemNotification;
import com.aba1.entity.po.UserInfo;
import com.aba1.service.PostInfoService;
import com.aba1.service.SystemNotificationService;
import com.aba1.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 系统通知辅助类
 * 用于统一处理系统通知的创建和发送
 */
@Component
@Slf4j
public class SystemNotificationHelper {

    @Resource
    private SystemNotificationService systemNotificationService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private PostInfoService postInfoService;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    /**
     * 发送关注通知
     *
     * @param followerId 关注者ID
     * @param followedId 被关注者ID
     */
    public void sendFollowNotification(Integer followerId, Integer followedId) {
        try {
            UserInfo follower = userInfoService.getUserInfoByUserId(followerId);
            if (follower == null) {
                log.warn("发送关注通知失败，关注者不存在：{}", followerId);
                return;
            }

            String content = follower.getNickName() + " 关注了你";
            createAndSendNotification(followerId, followedId, NotificationTypeEnum.FOLLOW,
                    content, null, null);
        } catch (Exception e) {
            log.error("发送关注通知失败", e);
        }
    }

    /**
     * 发送评论点赞通知
     *
     * @param likerId        点赞者ID
     * @param commentOwnerId 评论所有者ID
     * @param commentId      评论ID
     * @param postId         动态ID
     */
    public void sendCommentLikeNotification(Integer likerId, Integer commentOwnerId, Integer commentId, Integer postId) {
        try {
            if (commentOwnerId.equals(likerId)) {
                return; // 自己点赞自己的评论，不发送通知
            }

            UserInfo liker = userInfoService.getUserInfoByUserId(likerId);
            if (liker == null) {
                log.warn("发送评论点赞通知失败，点赞者不存在：{}", likerId);
                return;
            }

            String content = liker.getNickName() + " 点赞了你的评论";
            createAndSendNotification(likerId, commentOwnerId, NotificationTypeEnum.LIKE,
                    content, commentId, postId);
        } catch (Exception e) {
            log.error("发送评论点赞通知失败", e);
        }
    }

    /**
     * 发送动态点赞通知
     *
     * @param likerId 点赞者ID
     * @param postId  动态ID
     */
    public void sendPostLikeNotification(Integer likerId, Integer postId) {
        try {
            PostInfo post = postInfoService.getPostInfoByPostId(postId);
            if (post == null || post.getUserId().equals(likerId)) {
                return; // 动态不存在或自己点赞自己的动态，不发送通知
            }

            UserInfo liker = userInfoService.getUserInfoByUserId(likerId);
            if (liker == null) {
                log.warn("发送动态点赞通知失败，点赞者不存在：{}", likerId);
                return;
            }

            String content = liker.getNickName() + " 点赞了你的动态";
            createAndSendNotification(likerId, post.getUserId(), NotificationTypeEnum.LIKE,
                    content, null, postId);
        } catch (Exception e) {
            log.error("发送动态点赞通知失败", e);
        }
    }

    /**
     * 发送动态收藏通知
     *
     * @param collectorId 收藏者ID
     * @param postId      动态ID
     */
    public void sendPostCollectNotification(Integer collectorId, Integer postId) {
        try {
            PostInfo post = postInfoService.getPostInfoByPostId(postId);
            if (post == null || post.getUserId().equals(collectorId)) {
                return; // 动态不存在或自己收藏自己的动态，不发送通知
            }

            UserInfo collector = userInfoService.getUserInfoByUserId(collectorId);
            if (collector == null) {
                log.warn("发送动态收藏通知失败，收藏者不存在：{}", collectorId);
                return;
            }

            String content = collector.getNickName() + " 收藏了你的动态";
            createAndSendNotification(collectorId, post.getUserId(), NotificationTypeEnum.COLLECT,
                    content, null, postId);
        } catch (Exception e) {
            log.error("发送动态收藏通知失败", e);
        }
    }

    /**
     * 发送评论通知（评论动态）
     *
     * @param commenterId 评论者ID
     * @param postId      动态ID
     * @param commentId   评论ID
     * @param content     评论内容
     */
    public void sendPostCommentNotification(Integer commenterId, Integer postId, Integer commentId, String content) {
        try {
            PostInfo post = postInfoService.getPostInfoByPostId(postId);
            if (post == null || post.getUserId().equals(commenterId)) {
                return; // 动态不存在或自己评论自己的动态，不发送通知
            }

            UserInfo commenter = userInfoService.getUserInfoByUserId(commenterId);
            if (commenter == null) {
                log.warn("发送评论通知失败，评论者不存在：{}", commenterId);
                return;
            }

            // 截取评论内容，最多显示30个字符
            String shortContent = content;
            if (content != null && content.length() > 30) {
                shortContent = content.substring(0, 30) + "...";
            }

            String notificationContent = commenter.getNickName() + " 评论了你的动态：" + shortContent;
            createAndSendNotification(commenterId, post.getUserId(), NotificationTypeEnum.COMMENT,
                    notificationContent, commentId, postId);
        } catch (Exception e) {
            log.error("发送评论通知失败", e);
        }
    }

    /**
     * 发送回复通知（回复评论）
     *
     * @param replierId     回复者ID
     * @param replyToUserId 被回复者ID
     * @param commentId     评论ID
     * @param postId        动态ID
     * @param content       回复内容
     */
    public void sendReplyNotification(Integer replierId, Integer replyToUserId, Integer commentId, Integer postId, String content) {
        try {
            if (replyToUserId.equals(replierId)) {
                return; // 自己回复自己，不发送通知
            }

            UserInfo replier = userInfoService.getUserInfoByUserId(replierId);
            if (replier == null) {
                log.warn("发送回复通知失败，回复者不存在：{}", replierId);
                return;
            }

            // 截取回复内容，最多显示30个字符
            String shortContent = content;
            if (content != null && content.length() > 30) {
                shortContent = content.substring(0, 30) + "...";
            }

            String notificationContent = replier.getNickName() + " 回复你：" + shortContent;
            createAndSendNotification(replierId, replyToUserId, NotificationTypeEnum.REPLY,
                    notificationContent, commentId, postId);
        } catch (Exception e) {
            log.error("发送回复通知失败", e);
        }
    }

    /**
     * 发送敏感词警告通知
     *
     * @param userId 用户ID
     */
    public void sendSensitiveWordWarning(Integer userId) {
        try {
            if (userId == null) {
                log.warn("发送敏感词警告失败，用户ID为空");
                return;
            }

            String content = "您发布的内容含有敏感词，可能会导致限流";
            // senderId 设为 0 表示系统消息
            createAndSendNotification(0, userId, NotificationTypeEnum.SYSTEM,
                    content, null, null);
            log.info("已向用户 {} 发送敏感词警告通知", userId);
        } catch (Exception e) {
            log.error("发送敏感词警告失败", e);
        }
    }

    /**
     * 创建并发送通知
     *
     * @param senderId         发送者ID
     * @param receiverId       接收者ID
     * @param notificationType 通知类型
     * @param content          通知内容
     * @param commentId        评论ID（可选）
     * @param postId           动态ID（可选）
     */
    private void createAndSendNotification(Integer senderId, Integer receiverId,
                                           NotificationTypeEnum notificationType,
                                           String content, Integer commentId, Integer postId) {
        // 创建系统通知对象
        SystemNotification notification = new SystemNotification();
        notification.setSenderId(senderId);
        notification.setReceiverId(receiverId);
        notification.setContent(content);
        notification.setSendTime(new Date());
        notification.setReadStatus(0); // 未读
        notification.setNotificationType(notificationType.getType());

        // 设置相关ID（优先使用评论ID，其次使用动态ID）
        if (commentId != null) {
            notification.setRelatedId(commentId);
        } else if (postId != null) {
            notification.setRelatedId(postId);
        }

        // 保存通知到数据库
        systemNotificationService.add(notification);
        log.info("系统通知已保存：发送者={}, 接收者={}, 类型={}, 内容={}",
                senderId, receiverId, notificationType.getDesc(), content);

        // 发布通知事件，用于WebSocket实时推送
        try {
            eventPublisher.publishEvent(new SystemNotificationEvent(this, notification));
            log.debug("系统通知事件已发布：messageId={}", notification.getMessageId());
        } catch (Exception e) {
            log.error("发布系统通知事件失败", e);
        }
    }
}
