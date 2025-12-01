package com.aba1.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.util.Date;


/**
 * 成片表
 */
public class PhotoFinal implements Serializable {


    /**
     * 成片id
     */
    private Integer photoId;

    /**
     * 订单id
     */
    private Integer orderId;

    /**
     * 成片文件路径
     */
    private String filePath;

    /**
     * 上传时间
     */
    private Date uploadTime;

    public Integer getPhotoId() {
        return this.photoId;
    }

    public void setPhotoId(Integer photoId) {
        this.photoId = photoId;
    }

    public Integer getOrderId() {
        return this.orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Date getUploadTime() {
        return this.uploadTime;
    }

    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getFilePath() {
        return this.filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public String toString() {
        return "photoId:" + (photoId == null ? "空" : photoId) + "，orderId:" + (orderId == null ? "空" : orderId) + "，filePath:" + (filePath == null ? "空" : filePath) + "，uploadTime:" + (uploadTime == null ? "空" : uploadTime);
    }
}
