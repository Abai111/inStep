package com.aba1.entity.query;


/**
 * 需求招募表参数
 */
public class WantedInfoQuery extends BaseParam {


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

    private String titleFuzzy;

    /**
     * 内容
     */
    private String content;

    private String contentFuzzy;

    /**
     * 分类id
     */
    private Integer categoryId;

    /**
     * 示例照片，接单必须，互勉可空
     */
    private String image;

    private String imageFuzzy;

    /**
     * 需求对象 0：模特 1：摄影
     */
    private Integer needType;

    /**
     * 招募类型 0：互勉 1：接单
     */
    private Integer wantedType;

    private String ipAddress;
    private String money;

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMoney() {
        return money;
    }

    public void setMoney(String money) {
        this.money = money;
    }

    public Integer getWantedId() {
        return this.wantedId;
    }

    public void setWantedId(Integer wantedId) {
        this.wantedId = wantedId;
    }

    public Integer getUserId() {
        return this.userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitleFuzzy() {
        return this.titleFuzzy;
    }

    public void setTitleFuzzy(String titleFuzzy) {
        this.titleFuzzy = titleFuzzy;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentFuzzy() {
        return this.contentFuzzy;
    }

    public void setContentFuzzy(String contentFuzzy) {
        this.contentFuzzy = contentFuzzy;
    }

    public Integer getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImageFuzzy() {
        return this.imageFuzzy;
    }

    public void setImageFuzzy(String imageFuzzy) {
        this.imageFuzzy = imageFuzzy;
    }

    public Integer getNeedType() {
        return this.needType;
    }

    public void setNeedType(Integer needType) {
        this.needType = needType;
    }

    public Integer getWantedType() {
        return this.wantedType;
    }

    public void setWantedType(Integer wantedType) {
        this.wantedType = wantedType;
    }

}
