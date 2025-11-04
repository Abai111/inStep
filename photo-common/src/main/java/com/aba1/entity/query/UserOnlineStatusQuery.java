package com.aba1.entity.query;

/**
 * 用户在线状态表参数
 */
public class UserOnlineStatusQuery extends BaseParam {


    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 在线状态：0-离线 1-在线
     */
    private Integer onlineStatus;

    /**
     * 最后心跳时间
     */
    private String lastHeartbeatTime;

    private String lastHeartbeatTimeStart;

    private String lastHeartbeatTimeEnd;

    /**
     * IP地址
     */
    private String ipAddress;

    private String ipAddressFuzzy;

    /**
     * 更新时间
     */
    private String updateTime;

    private String updateTimeStart;

    private String updateTimeEnd;

    public Integer getUserId() {
        return this.userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getOnlineStatus() {
        return this.onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getLastHeartbeatTime() {
        return this.lastHeartbeatTime;
    }

    public void setLastHeartbeatTime(String lastHeartbeatTime) {
        this.lastHeartbeatTime = lastHeartbeatTime;
    }

    public String getLastHeartbeatTimeStart() {
        return this.lastHeartbeatTimeStart;
    }

    public void setLastHeartbeatTimeStart(String lastHeartbeatTimeStart) {
        this.lastHeartbeatTimeStart = lastHeartbeatTimeStart;
    }

    public String getLastHeartbeatTimeEnd() {
        return this.lastHeartbeatTimeEnd;
    }

    public void setLastHeartbeatTimeEnd(String lastHeartbeatTimeEnd) {
        this.lastHeartbeatTimeEnd = lastHeartbeatTimeEnd;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getIpAddressFuzzy() {
        return this.ipAddressFuzzy;
    }

    public void setIpAddressFuzzy(String ipAddressFuzzy) {
        this.ipAddressFuzzy = ipAddressFuzzy;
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
