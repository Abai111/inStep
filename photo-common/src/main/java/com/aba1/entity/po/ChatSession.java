package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 聊天会话表
 */
public class ChatSession implements Serializable {


    /**
     * 会话ID
     */
    private Integer sessionId;

    /**
     * 用户1ID
     */
    private Integer user1Id;

    /**
     * 用户2ID
     */
    private Integer user2Id;

    /**
     * 最后一条消息ID
     */
    private Integer lastMessageId;

    /**
     * 最后消息时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastMessageTime;

    /**
     * 用户1未读消息数
     */
    private Integer unreadCount1;

    /**
     * 用户2未读消息数
     */
    private Integer unreadCount2;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 招募信息ID
     */
    private Integer wantedInfoId;

    /**
     * 会话中与当前登录用户对话的对方用户ID（仅用于接口返回，不参与持久化）
     */
    private Integer otherUserId;

    /**
     * 对方用户昵称（仅用于接口返回，不参与持久化）
     */
    private String otherNickName;

    /**
     * 对方用户头像（仅用于接口返回，不参与持久化）
     */
    private String otherAvatar;

    /**
     * 最后一条消息内容（仅用于接口返回，不参与持久化）
     */
    private String lastMessageContent;

    public Integer getWantedInfoId() {
        return wantedInfoId;
    }

    public void setWantedInfoId(Integer wantedInfoId) {
        this.wantedInfoId = wantedInfoId;
    }

    public Integer getSessionId() {
        return this.sessionId;
    }

    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getUser1Id() {
        return this.user1Id;
    }

    public void setUser1Id(Integer user1Id) {
        this.user1Id = user1Id;
    }

    public Integer getUser2Id() {
        return this.user2Id;
    }

    public void setUser2Id(Integer user2Id) {
        this.user2Id = user2Id;
    }

    public Integer getLastMessageId() {
        return this.lastMessageId;
    }

    public void setLastMessageId(Integer lastMessageId) {
        this.lastMessageId = lastMessageId;
    }

    public Date getLastMessageTime() {
        return this.lastMessageTime;
    }

    public void setLastMessageTime(Date lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public Integer getUnreadCount1() {
        return this.unreadCount1;
    }

    public void setUnreadCount1(Integer unreadCount1) {
        this.unreadCount1 = unreadCount1;
    }

    public Integer getUnreadCount2() {
        return this.unreadCount2;
    }

    public void setUnreadCount2(Integer unreadCount2) {
        this.unreadCount2 = unreadCount2;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(Integer otherUserId) {
        this.otherUserId = otherUserId;
    }

    public String getOtherNickName() {
        return otherNickName;
    }

    public void setOtherNickName(String otherNickName) {
        this.otherNickName = otherNickName;
    }

    public String getOtherAvatar() {
        return otherAvatar;
    }

    public void setOtherAvatar(String otherAvatar) {
        this.otherAvatar = otherAvatar;
    }

    public String getLastMessageContent() {
        return lastMessageContent;
    }

    public void setLastMessageContent(String lastMessageContent) {
        this.lastMessageContent = lastMessageContent;
    }

    @Override
    public String toString() {
        return "会话ID:" + (sessionId == null ? "空" : sessionId) + "，用户1ID:" + (user1Id == null ? "空" : user1Id) + "，用户2ID:" + (user2Id == null ? "空" : user2Id) + "，最后一条消息ID:" + (lastMessageId == null ? "空" : lastMessageId) + "，最后消息时间:" + (lastMessageTime == null ? "空" : DateUtil.format(lastMessageTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，用户1未读消息数:" + (unreadCount1 == null ? "空" : unreadCount1) + "，用户2未读消息数:" + (unreadCount2 == null ? "空" : unreadCount2) + "，创建时间:" + (createTime == null ? "空" : DateUtil.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，更新时间:" + (updateTime == null ? "空" : DateUtil.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
    }
}
