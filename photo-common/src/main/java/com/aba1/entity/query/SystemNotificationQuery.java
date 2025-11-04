package com.aba1.entity.query;

/**
 * 实时消息表参数
 */
public class SystemNotificationQuery extends BaseParam {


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

    private String contentFuzzy;

    /**
     * 发送时间
     */
    private String sendTime;

    private String sendTimeStart;

    private String sendTimeEnd;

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

    private String notificationTitleFuzzy;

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

    public String getContentFuzzy() {
        return this.contentFuzzy;
    }

    public void setContentFuzzy(String contentFuzzy) {
        this.contentFuzzy = contentFuzzy;
    }

    public String getSendTime() {
        return this.sendTime;
    }

    public void setSendTime(String sendTime) {
        this.sendTime = sendTime;
    }

    public String getSendTimeStart() {
        return this.sendTimeStart;
    }

    public void setSendTimeStart(String sendTimeStart) {
        this.sendTimeStart = sendTimeStart;
    }

    public String getSendTimeEnd() {
        return this.sendTimeEnd;
    }

    public void setSendTimeEnd(String sendTimeEnd) {
        this.sendTimeEnd = sendTimeEnd;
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

    public String getNotificationTitleFuzzy() {
        return this.notificationTitleFuzzy;
    }

    public void setNotificationTitleFuzzy(String notificationTitleFuzzy) {
        this.notificationTitleFuzzy = notificationTitleFuzzy;
    }

}
