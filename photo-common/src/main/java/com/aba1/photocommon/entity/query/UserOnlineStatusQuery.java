package com.aba1.photocommon.entity.query;

/**
 * 用户在线状态表参数
 */
public class UserOnlineStatusQuery extends BaseParam {


    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 在线状态 0:离线 1:在线
     */
    private Integer isOnline;

    /**
     * 最后心跳时间
     */
    private String lastHeartbeat;

    private String lastHeartbeatStart;

    private String lastHeartbeatEnd;

    public Integer getUserId() {
        return this.userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getIsOnline() {
        return this.isOnline;
    }

    public void setIsOnline(Integer isOnline) {
        this.isOnline = isOnline;
    }

    public String getLastHeartbeat() {
        return this.lastHeartbeat;
    }

    public void setLastHeartbeat(String lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }

    public String getLastHeartbeatStart() {
        return this.lastHeartbeatStart;
    }

    public void setLastHeartbeatStart(String lastHeartbeatStart) {
        this.lastHeartbeatStart = lastHeartbeatStart;
    }

    public String getLastHeartbeatEnd() {
        return this.lastHeartbeatEnd;
    }

    public void setLastHeartbeatEnd(String lastHeartbeatEnd) {
        this.lastHeartbeatEnd = lastHeartbeatEnd;
    }

}
