package com.aba1.entity.query;

import java.math.BigDecimal;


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
     * 排除的用户id（不查询该用户的招募）
     */
    private Integer excludeUserId;

	/**
	 * 标题
	 */
	private String title;

	private String titleFuzzy;

	/**
	 *
	 */
	private String tags;

	private String tagsFuzzy;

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
	 * 需求对象 0：模特 1：摄影
	 */
	private Integer needType;

	/**
	 * 招募类型 0：互勉 1：接单
	 */
	private Integer wantedType;

    /**
     * 招募状态 0：正在招募中 1：招募完毕
     */
    private Integer status;

	/**
	 *
	 */
	private String ipAddress;

	private String ipAddressFuzzy;

	/**
	 *
	 */
	private BigDecimal money;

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

    public Integer getExcludeUserId() {
        return this.excludeUserId;
    }

    public void setExcludeUserId(Integer excludeUserId) {
        this.excludeUserId = excludeUserId;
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

	public String getTags() {
		return this.tags;
	}

	public void setTags(String tags) {
		this.tags = tags;
	}

	public String getTagsFuzzy() {
		return this.tagsFuzzy;
	}

	public void setTagsFuzzy(String tagsFuzzy){
		this.tagsFuzzy = tagsFuzzy;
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

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

	public BigDecimal getMoney(){
		return this.money;
	}

	public void setMoney(BigDecimal money) {
		this.money = money;
	}

}
