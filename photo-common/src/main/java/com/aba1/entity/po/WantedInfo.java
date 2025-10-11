package com.aba1.entity.po;

import java.io.Serializable;
import java.math.BigDecimal;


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
	 *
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
	 *
	 */
	private String ipAddress;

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

	public String getIpAddress() {
		return this.ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public BigDecimal getMoney() {
		return this.money;
	}

	public void setMoney(BigDecimal money) {
		this.money = money;
	}

	@Override
	public String toString() {
		return "需求id:" + (wantedId == null ? "空" : wantedId) + "，用户id:" + (userId == null ? "空" : userId) + "，标题:" + (title == null ? "空" : title) + "，tags:" + (tags == null ? "空" : tags) + "，内容:" + (content == null ? "空" : content) + "，分类id:" + (categoryId == null ? "空" : categoryId) + "，需求对象 0：模特 1：摄影:" + (needType == null ? "空" : needType) + "，招募类型 0：互勉 1：接单:" + (wantedType == null ? "空" : wantedType) + "，ipAddress:" + (ipAddress == null ? "空" : ipAddress) + "，money:"+(money == null ? "空" : money);
	}
}
