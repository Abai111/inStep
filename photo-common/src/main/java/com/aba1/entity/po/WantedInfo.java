package com.aba1.entity.po;

import java.io.Serializable;
import java.util.Date;


/**
 * 需求招募表
 */
public class WantedInfo implements Serializable {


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

    /**
     * 招募状态 0：正在招募中 1：招募完毕
     */
    private Integer status;

	/**
	 *
	 */
	private String ipAddress;

	/**
	 *
     */
    private Double money;

	/**
	 * 创建时间
	 */
	private Date createTime;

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

	public String getTags() {
		return this.tags;
	}

	public void setTags(String tags) {
		this.tags = tags;
	}

	public String getContent() {
		return this.content;
	}

	public void setContent(String content) {
		this.content = content;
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

    public Double getMoney() {
		return this.money;
    }

    public void setMoney(Double money) {
		this.money = money;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String toString() {
		return "需求id:" + (wantedId == null ? "空" : wantedId) + "，用户id:" + (userId == null ? "空" : userId) + "，标题:" + (title == null ? "空" : title) + "，tags:" + (tags == null ? "空" : tags) + "，内容:" + (content == null ? "空" : content) + "，分类id:" + (categoryId == null ? "空" : categoryId) + "，需求对象 0：模特 1：摄影:" + (needType == null ? "空" : needType) + "，招募类型 0：互勉 1：接单:" + (wantedType == null ? "空" : wantedType) + "，ipAddress:" + (ipAddress == null ? "空" : ipAddress) + "，money:" + (money == 0 ? "空" : money);
	}
}
