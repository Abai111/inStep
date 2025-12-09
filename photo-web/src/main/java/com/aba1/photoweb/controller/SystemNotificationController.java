package com.aba1.photoweb.controller;

import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.SystemNotification;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.query.SystemNotificationQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.exception.BusinessException;
import com.aba1.service.CommentInfoService;
import com.aba1.service.SystemNotificationService;
import com.aba1.service.UserInfoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 系统通知 Controller
 */
@RestController
@RequestMapping("/notification")
public class SystemNotificationController extends ABaseController {

    @Resource
    private SystemNotificationService systemNotificationService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private CommentInfoService commentInfoService;

    /**
     * 获取通知列表（分页）
     */
    @RequestMapping("/loadNotifications")
    public ResponseVO loadNotifications(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize,
            @RequestParam(value = "notificationType", required = false) Integer notificationType,
            @RequestParam(value = "readStatus", required = false) Integer readStatus) {

        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotificationQuery query = new SystemNotificationQuery();
        query.setReceiverId(tokenUserInfoDto.getUserId());
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setOrderBy("send_time desc");

        if (notificationType != null) {
            query.setNotificationType(notificationType);
        }

        if (readStatus != null) {
            query.setReadStatus(readStatus);
        }

        PaginationResultVO<SystemNotification> result = systemNotificationService.findListByPage(query);

        // 填充发送者头像、昵称和postId
        if (result != null && result.getList() != null) {
            for (SystemNotification notification : result.getList()) {
                if (notification.getSenderId() != null) {
                    UserInfo sender = userInfoService.getUserInfoByUserId(notification.getSenderId());
                    if (sender != null) {
                        notification.setSenderAvatar(sender.getAvatar());
                        notification.setSenderNickname(sender.getNickName());
                    }
                }
                // 填充postId（对于评论和回复通知）
                fillPostId(notification);
            }
        }

        return getSuccessResponseVO(result);
    }

    /**
     * 获取未读通知数量
     */
    @RequestMapping("/getUnreadCount")
    public ResponseVO getUnreadCount() {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotificationQuery query = new SystemNotificationQuery();
        query.setReceiverId(tokenUserInfoDto.getUserId());
        query.setReadStatus(0); // 未读

        Integer count = systemNotificationService.findCountByParam(query);
        return getSuccessResponseVO(count);
    }

    /**
     * 标记通知为已读
     */
    @RequestMapping("/markAsRead")
    public ResponseVO markAsRead(@RequestParam("messageId") Integer messageId) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotification notification = systemNotificationService.getSystemNotificationByMessageId(messageId);
        if (notification == null) {
            return getBusinessErrorResponseVO(new BusinessException("通知不存在"), null);
        }

        if (!notification.getReceiverId().equals(tokenUserInfoDto.getUserId())) {
            return getBusinessErrorResponseVO(new BusinessException("无权限操作"), null);
        }

        SystemNotification updateBean = new SystemNotification();
        updateBean.setReadStatus(1); // 已读
        systemNotificationService.updateSystemNotificationByMessageId(updateBean, messageId);

        return getSuccessResponseVO(null);
    }

    /**
     * 标记所有通知为已读
     */
    @RequestMapping("/markAllAsRead")
    public ResponseVO markAllAsRead() {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotificationQuery query = new SystemNotificationQuery();
        query.setReceiverId(tokenUserInfoDto.getUserId());
        query.setReadStatus(0); // 未读

        SystemNotification updateBean = new SystemNotification();
        updateBean.setReadStatus(1); // 已读
        systemNotificationService.updateByParam(updateBean, query);

        return getSuccessResponseVO(null);
    }

    /**
     * 删除通知
     */
    @RequestMapping("/deleteNotification")
    public ResponseVO deleteNotification(@RequestParam("messageId") Integer messageId) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotification notification = systemNotificationService.getSystemNotificationByMessageId(messageId);
        if (notification == null) {
            return getBusinessErrorResponseVO(new BusinessException("通知不存在"), null);
        }

        if (!notification.getReceiverId().equals(tokenUserInfoDto.getUserId())) {
            return getBusinessErrorResponseVO(new BusinessException("无权限操作"), null);
        }

        systemNotificationService.deleteSystemNotificationByMessageId(messageId);
        return getSuccessResponseVO(null);
    }

    /**
     * 清空已读通知
     */
    @RequestMapping("/clearReadNotifications")
    public ResponseVO clearReadNotifications() {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotificationQuery query = new SystemNotificationQuery();
        query.setReceiverId(tokenUserInfoDto.getUserId());
        query.setReadStatus(1); // 已读

        systemNotificationService.deleteByParam(query);
        return getSuccessResponseVO(null);
    }

    /**
     * 获取最近的未读通知（用于顶部通知栏）
     */
    @RequestMapping("/getRecentUnread")
    public ResponseVO getRecentUnread(@RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        if (tokenUserInfoDto == null) {
            return getBusinessErrorResponseVO(new BusinessException("请先登录"), null);
        }

        SystemNotificationQuery query = new SystemNotificationQuery();
        query.setReceiverId(tokenUserInfoDto.getUserId());
        query.setReadStatus(0); // 未读
        query.setPageNo(1);
        query.setPageSize(limit);
        query.setOrderBy("send_time desc");

        List<SystemNotification> notifications = systemNotificationService.findListByParam(query);

        // 填充发送者头像、昵称和postId
        if (notifications != null) {
            for (SystemNotification notification : notifications) {
                if (notification.getSenderId() != null) {
                    UserInfo sender = userInfoService.getUserInfoByUserId(notification.getSenderId());
                    if (sender != null) {
                        notification.setSenderAvatar(sender.getAvatar());
                        notification.setSenderNickname(sender.getNickName());
                    }
                }
                // 填充postId（对于评论和回复通知）
                fillPostId(notification);
            }
        }

        return getSuccessResponseVO(notifications);
    }

    /**
     * 填充postId（对于评论、回复、点赞评论等通知）
     * 注意：点赞通知的relatedId可能是postId（点赞动态）或commentId（点赞评论）
     */
    private void fillPostId(SystemNotification notification) {
        Integer notificationType = notification.getNotificationType();
        Integer relatedId = notification.getRelatedId();

        // 类型 4-评论 6-回复，relatedId 是 commentId
        if ((notificationType == 4 || notificationType == 6) && relatedId != null) {
            CommentInfo comment = commentInfoService.getCommentInfoByCommentId(relatedId);
            if (comment != null) {
                notification.setPostId(Integer.valueOf(comment.getPostId()));
            }
        }
        // 类型 2-点赞，relatedId 可能是 postId 或 commentId，需要判断
        else if (notificationType == 2 && relatedId != null) {
            // 先尝试作为 commentId 查询
            CommentInfo comment = commentInfoService.getCommentInfoByCommentId(relatedId);
            if (comment != null) {
                // relatedId 是 commentId（点赞评论）
                notification.setPostId(Integer.valueOf(comment.getPostId()));
            } else {
                // relatedId 是 postId（点赞动态）
                notification.setPostId(relatedId);
            }
        }
        // 类型 3-收藏，relatedId 直接是 postId
        else if (notificationType == 3 && relatedId != null) {
            notification.setPostId(relatedId);
        }
        // 类型 5-关注，不需要postId
    }
}
