package com.aba1.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.util.Date;


/**
 * 底片表
 */
public class PhotoInit implements Serializable {


    /**
     * 底片id
     */
    private Integer photoId;

    /**
     * 订单id
     */
    private Integer orderId;

    /**
     * 底片文件路径
     */
    private String filePath;

    /**
     * 是否被模特选中 0:未选中 1:已选中
     */
    private Integer isSelected;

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

    public Integer getIsSelected() {
        return this.isSelected;
    }

    public void setIsSelected(Integer isSelected) {
        this.isSelected = isSelected;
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
        return "photoId:" + (photoId == null ? "空" : photoId) + "，orderId:" + (orderId == null ? "空" : orderId) + "，filePath:" + (filePath == null ? "空" : filePath) + "，isSelected:" + (isSelected == null ? "空" : isSelected) + "，uploadTime:" + (uploadTime == null ? "空" : uploadTime);
    }
}
