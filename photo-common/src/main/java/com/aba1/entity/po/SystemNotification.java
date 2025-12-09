package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 实时消息表
 */
public class SystemNotification implements Serializable {


    /**
     * 消息id
     */
    private Integer messageId;

    /**
     * 发送者id
     */
    private Integer senderId;

    /**
     * 接收者id
     */
    private Integer receiverId;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 发送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    /**
     * 已读状态：0-未读 1-已读
     */
    private Integer readStatus;

    /**
     * 通知类型：1-系统消息 2-点赞 3-收藏 4-评论 5-关注
     */
    private Integer notificationType;

    /**
     * 相关ID（如帖子ID、评论ID等）
     */
    private Integer relatedId;

    /**
     * 通知标题
     */
    private String notificationTitle;

    /**
     * 发送者头像（非数据库字段，用于前端展示）
     */
    private String senderAvatar;

    /**
     * 发送者昵称（非数据库字段，用于前端展示）
     */
    private String senderNickname;

    /**
     * 动态ID（非数据库字段，用于前端跳转）
     */
    private Integer postId;

    public Integer getMessageId() {
        return this.messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public Integer getSenderId() {
        return this.senderId;
    }

    public void setSenderId(Integer senderId) {
        this.senderId = senderId;
    }

    public Integer getReceiverId() {
        return this.receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getSendTime() {
        return this.sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public Integer getReadStatus() {
        return this.readStatus;
    }

    public void setReadStatus(Integer readStatus) {
        this.readStatus = readStatus;
    }

    public Integer getNotificationType() {
        return this.notificationType;
    }

    public void setNotificationType(Integer notificationType) {
        this.notificationType = notificationType;
    }

    public Integer getRelatedId() {
        return this.relatedId;
    }

    public void setRelatedId(Integer relatedId) {
        this.relatedId = relatedId;
    }

    public String getNotificationTitle() {
        return this.notificationTitle;
    }

    public void setNotificationTitle(String notificationTitle) {
        this.notificationTitle = notificationTitle;
    }

    public String getSenderAvatar() {
        return senderAvatar;
    }

    public void setSenderAvatar(String senderAvatar) {
        this.senderAvatar = senderAvatar;
    }

    public String getSenderNickname() {
        return senderNickname;
    }

    public void setSenderNickname(String senderNickname) {
        this.senderNickname = senderNickname;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    @Override
    public String toString() {
        return "消息id:" + (messageId == null ? "空" : messageId) + "，发送者id:" + (senderId == null ? "空" : senderId) + "，接收者id:" + (receiverId == null ? "空" : receiverId) + "，通知内容:" + (content == null ? "空" : content) + "，发送时间:" + (sendTime == null ? "空" : DateUtil.format(sendTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，已读状态：0-未读 1-已读:" + (readStatus == null ? "空" : readStatus) + "，通知类型：1-系统消息 2-点赞 3-收藏 4-评论 5-关注:" + (notificationType == null ? "空" : notificationType) + "，相关ID（如帖子ID、评论ID等）:" + (relatedId == null ? "空" : relatedId) + "，通知标题:" + (notificationTitle == null ? "空" : notificationTitle);
    }
}
