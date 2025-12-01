package com.aba1.entity.vo;

import com.aba1.entity.po.WantedImage;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

public class WantedInfoVO {
    /**
     * 需求id
     */
    private Integer wantedId;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 标题
     */
    private String title;

    /**
     * 标签
     */
    private String tags;

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    /**
     * 内容
     */
    private String content;

    /**
     * 分类id
     */
    private Integer categoryId;

    /**
     * 需求对象 0：模特 1：摄影
     */
    private Integer needType;

    /**
     * 招募类型 0：互勉 1：接单
     */
    private Integer wantedType;

    private String ipAddress;

    private Double money;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 图片路径
     */
    private List<WantedImage> wantedImagesPath;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 类别名称
     */
    private String categoryName;


    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public Integer getWantedId() {
        return wantedId;
    }

    public void setWantedId(Integer wantedId) {
        this.wantedId = wantedId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getNeedType() {
        return needType;
    }

    public void setNeedType(Integer needType) {
        this.needType = needType;
    }

    public Integer getWantedType() {
        return wantedType;
    }

    public void setWantedType(Integer wantedType) {
        this.wantedType = wantedType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public List<WantedImage> getWantedImagesPath() {
        return wantedImagesPath;
    }

    public void setWantedImagesPath(List<WantedImage> wantedImagesPath) {
        this.wantedImagesPath = wantedImagesPath;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
