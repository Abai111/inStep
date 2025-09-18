package com.aba1.photocommon.entity.po;

import com.aba1.photocommon.entity.enums.DateTimePatternEnum;
import com.aba1.photocommon.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 实时消息表
 */
public class MessageInfo implements Serializable {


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
     * 消息内容
     */
    private String content;

    /**
     * 发送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    /**
     * 已读状态 0:未读 1:已读
     */
    private Integer readStatus;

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

    @Override
    public String toString() {
        return "消息id:" + (messageId == null ? "空" : messageId) + "，发送者id:" + (senderId == null ? "空" : senderId) + "，接收者id:" + (receiverId == null ? "空" : receiverId) + "，消息内容:" + (content == null ? "空" : content) + "，发送时间:" + (sendTime == null ? "空" : DateUtil.format(sendTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，已读状态 0:未读 1:已读:" + (readStatus == null ? "空" : readStatus);
    }
}
