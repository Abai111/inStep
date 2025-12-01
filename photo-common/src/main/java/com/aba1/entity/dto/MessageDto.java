package com.aba1.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class MessageDto implements Serializable {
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

    /**
     * 招募信息ID（用于合作消息）
     */
    private Integer wantedId;

    /**
     * 订单ID（合作确认后生成的订单）
     */
    private Integer orderId;
}
