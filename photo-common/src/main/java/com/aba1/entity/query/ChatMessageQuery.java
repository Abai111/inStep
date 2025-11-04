package com.aba1.entity.query;

/**
 * 聊天消息表参数
 */
public class ChatMessageQuery extends BaseParam {


    /**
     * 消息ID
     */
    private Integer messageId;

    /**
     * 会话ID
     */
    private Integer sessionId;

    /**
     * 发送者ID
     */
    private Integer senderId;

    /**
     * 接收者ID
     */
    private Integer receiverId;

    /**
     * 消息类型：1-文本 2-图片
     */
    private Integer contentType;

    /**
     * 消息内容（文本内容或图片描述）
     */
    private String content;

    private String contentFuzzy;

    /**
     * 图片URL
     */
    private String fileUrl;

    private String fileUrlFuzzy;

    /**
     * 图片文件名
     */
    private String fileName;

    private String fileNameFuzzy;

    /**
     * 文件大小(字节)
     */
    private Integer fileSize;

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
     * 已读时间
     */
    private String readTime;

    private String readTimeStart;

    private String readTimeEnd;

    /**
     * 消息状态：1-正常
     */
    private Integer messageStatus;

    public Integer getMessageId() {
        return this.messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public Integer getSessionId() {
        return this.sessionId;
    }

    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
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

    public Integer getContentType() {
        return this.contentType;
    }

    public void setContentType(Integer contentType) {
        this.contentType = contentType;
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

    public String getFileUrl() {
        return this.fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileUrlFuzzy() {
        return this.fileUrlFuzzy;
    }

    public void setFileUrlFuzzy(String fileUrlFuzzy) {
        this.fileUrlFuzzy = fileUrlFuzzy;
    }

    public String getFileName() {
        return this.fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileNameFuzzy() {
        return this.fileNameFuzzy;
    }

    public void setFileNameFuzzy(String fileNameFuzzy) {
        this.fileNameFuzzy = fileNameFuzzy;
    }

    public Integer getFileSize() {
        return this.fileSize;
    }

    public void setFileSize(Integer fileSize) {
        this.fileSize = fileSize;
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

    public String getReadTime() {
        return this.readTime;
    }

    public void setReadTime(String readTime) {
        this.readTime = readTime;
    }

    public String getReadTimeStart() {
        return this.readTimeStart;
    }

    public void setReadTimeStart(String readTimeStart) {
        this.readTimeStart = readTimeStart;
    }

    public String getReadTimeEnd() {
        return this.readTimeEnd;
    }

    public void setReadTimeEnd(String readTimeEnd) {
        this.readTimeEnd = readTimeEnd;
    }

    public Integer getMessageStatus() {
        return this.messageStatus;
    }

    public void setMessageStatus(Integer messageStatus) {
        this.messageStatus = messageStatus;
    }

}
