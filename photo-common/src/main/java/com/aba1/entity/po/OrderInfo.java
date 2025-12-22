package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 订单表
 */
public class OrderInfo implements Serializable {


    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 发布者id
     */
    private Integer postId;

    /**
     * 接受者id
     */
    private Integer receiverId;

    /**
     * 需求id
     */
    private Integer wantedId;

    /**
     * 订单状态 0：待付款 1：待拍摄 2：已拍摄 3：已完成 4：已取消
     */
    private Integer orderStatus;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 招募标题（非持久化字段，用于列表展示）
     */
    private String wantedTitle;

    /**
     * 订单金额（非持久化字段，来自WantedInfo）
     */
    private Double money;

    /**
     * 需求对象类型（非持久化字段，来自WantedInfo）
     * 0：需要模特，1：需要摄影
     */
    private Integer needType;

    public Long getOrderId() {
        return this.orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getPostId() {
        return this.postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public Integer getReceiverId() {
        return this.receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getWantedId() {
        return this.wantedId;
    }

    public void setWantedId(Integer wantedId) {
        this.wantedId = wantedId;
    }

    public Integer getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getWantedTitle() {
        return wantedTitle;
    }

    public void setWantedTitle(String wantedTitle) {
        this.wantedTitle = wantedTitle;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public Integer getNeedType() {
        return this.needType;
    }

    public void setNeedType(Integer needType) {
        this.needType = needType;
    }

    @Override
    public String toString() {
        return "订单id:" + (orderId == null ? "空" : orderId) + ", 发布者id:" + (postId == null ? "空" : postId) + ", 接受者id:" + (receiverId == null ? "空" : receiverId) + ", 需求id:" + (wantedId == null ? "空" : wantedId) + ", 订单状态 0：待付款 1：待拍摄 2：已拍摄 3：已完成 4：已取消:" + (orderStatus == null ? "空" : orderStatus) + ", 创建时间:" + (createTime == null ? "空" : DateUtil.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
    }
}
