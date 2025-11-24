package com.aba1.entity.query;

/**
 * 聊天会话表参数
 */
public class ChatSessionQuery extends BaseParam {


    /**
     * 招募信息ID
     */
    private Integer wantedInfoId;

    public Integer getWantedInfoId() {
        return wantedInfoId;
    }

    public void setWantedInfoId(Integer wantedInfoId) {
        this.wantedInfoId = wantedInfoId;
    }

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
    private String lastMessageTime;

    private String lastMessageTimeStart;

    private String lastMessageTimeEnd;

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
    private String createTime;

    private String createTimeStart;

    private String createTimeEnd;

    /**
     * 更新时间
     */
    private String updateTime;

    private String updateTimeStart;

    private String updateTimeEnd;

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

    public String getLastMessageTime() {
        return this.lastMessageTime;
    }

    public void setLastMessageTime(String lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public String getLastMessageTimeStart() {
        return this.lastMessageTimeStart;
    }

    public void setLastMessageTimeStart(String lastMessageTimeStart) {
        this.lastMessageTimeStart = lastMessageTimeStart;
    }

    public String getLastMessageTimeEnd() {
        return this.lastMessageTimeEnd;
    }

    public void setLastMessageTimeEnd(String lastMessageTimeEnd) {
        this.lastMessageTimeEnd = lastMessageTimeEnd;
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

    public String getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getCreateTimeStart() {
        return this.createTimeStart;
    }

    public void setCreateTimeStart(String createTimeStart) {
        this.createTimeStart = createTimeStart;
    }

    public String getCreateTimeEnd() {
        return this.createTimeEnd;
    }

    public void setCreateTimeEnd(String createTimeEnd) {
        this.createTimeEnd = createTimeEnd;
    }

    public String getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateTimeStart() {
        return this.updateTimeStart;
    }

    public void setUpdateTimeStart(String updateTimeStart) {
        this.updateTimeStart = updateTimeStart;
    }

    public String getUpdateTimeEnd() {
        return this.updateTimeEnd;
    }

    public void setUpdateTimeEnd(String updateTimeEnd) {
        this.updateTimeEnd = updateTimeEnd;
    }

}
