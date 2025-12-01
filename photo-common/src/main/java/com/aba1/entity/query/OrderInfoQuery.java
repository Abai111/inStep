package com.aba1.entity.query;

import java.util.Date;


/**
 * 订单表参数
 */
public class OrderInfoQuery extends BaseParam {


    /**
     * 订单id
     */
    private Integer orderId;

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
     * 订单状态 0：待付款 1：待接单 2：已完成 3：已取消
     */
    private Integer orderStatus;

    /**
     * 创建时间
     */
    private String createTime;

    private String createTimeStart;

    private String createTimeEnd;

    public Integer getOrderId() {
        return this.orderId;
    }

    public void setOrderId(Integer orderId) {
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

}
