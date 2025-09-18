package com.aba1.photocommon.entity.po;

import com.aba1.photocommon.entity.enums.DateTimePatternEnum;
import com.aba1.photocommon.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 用户在线状态表
 */
public class UserOnlineStatus implements Serializable {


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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastHeartbeat;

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

    public Date getLastHeartbeat() {
        return this.lastHeartbeat;
    }

    public void setLastHeartbeat(Date lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }

    @Override
    public String toString() {
        return "用户id:" + (userId == null ? "空" : userId) + "，在线状态 0:离线 1:在线:" + (isOnline == null ? "空" : isOnline) + "，最后心跳时间:" + (lastHeartbeat == null ? "空" : DateUtil.format(lastHeartbeat, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
    }
}
