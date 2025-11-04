package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 聊天消息表
 */
public class ChatMessage implements Serializable {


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

    /**
     * 图片URL
     */
    private String fileUrl;

    /**
     * 图片文件名
     */
    private String fileName;

    /**
     * 文件大小(字节)
     */
    private Integer fileSize;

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
     * 已读时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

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

    public String getFileUrl() {
        return this.fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileName() {
        return this.fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getFileSize() {
        return this.fileSize;
    }

    public void setFileSize(Integer fileSize) {
        this.fileSize = fileSize;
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

    public Date getReadTime() {
        return this.readTime;
    }

    public void setReadTime(Date readTime) {
        this.readTime = readTime;
    }

    public Integer getMessageStatus() {
        return this.messageStatus;
    }

    public void setMessageStatus(Integer messageStatus) {
        this.messageStatus = messageStatus;
    }

    @Override
    public String toString() {
        return "消息ID:" + (messageId == null ? "空" : messageId) + "，会话ID:" + (sessionId == null ? "空" : sessionId) + "，发送者ID:" + (senderId == null ? "空" : senderId) + "，接收者ID:" + (receiverId == null ? "空" : receiverId) + "，消息类型：1-文本 2-图片:" + (contentType == null ? "空" : contentType) + "，消息内容（文本内容或图片描述）:" + (content == null ? "空" : content) + "，图片URL:" + (fileUrl == null ? "空" : fileUrl) + "，图片文件名:" + (fileName == null ? "空" : fileName) + "，文件大小(字节):" + (fileSize == null ? "空" : fileSize) + "，发送时间:" + (sendTime == null ? "空" : DateUtil.format(sendTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，已读状态：0-未读 1-已读:" + (readStatus == null ? "空" : readStatus) + "，已读时间:" + (readTime == null ? "空" : DateUtil.format(readTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，消息状态：1-正常:" + (messageStatus == null ? "空" : messageStatus);
    }
}
