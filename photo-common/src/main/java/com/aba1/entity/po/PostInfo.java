package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 帖子表
 */
public class PostInfo implements Serializable {


	/**
	 * 帖子id
	 */
	private Integer postId;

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
	 * 发布时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date postTime;

	/**
	 * 发布ip
	 */
	private String ipAddress;

	/**
	 * 点赞数
	 */
	private Integer likeCount;

	/**
	 * 评论数
	 */
	private Integer commentCount;

	/**
	 * 收藏数
	 */
	private Integer collectCount;

	/**
	 *
	 */
	private BigDecimal heat;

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

	public Integer getCollectCount() {
		return collectCount;
	}

	public void setCollectCount(Integer collectCount) {
		this.collectCount = collectCount;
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

	public Integer getPostId() {
		return this.postId;
	}

	public void setPostId(Integer postId) {
		this.postId = postId;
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

	public Date getPostTime() {
		return this.postTime;
	}

	public void setPostTime(Date postTime) {
		this.postTime = postTime;
	}

	public String getIpAddress() {
		return this.ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public Integer getLikeCount() {
		return this.likeCount;
	}

	public void setLikeCount(Integer likeCount) {
		this.likeCount = likeCount;
	}

	public Integer getCommentCount() {
		return this.commentCount;
	}

	public void setCommentCount(Integer commentCount){
		this.commentCount = commentCount;
	}

	public BigDecimal getHeat() {
		return this.heat;
	}

	public void setHeat(BigDecimal heat) {
		this.heat = heat;
	}

	@Override
	public String toString() {
		return "帖子id:" + (postId == null ? "空" : postId) + "，用户id:" + (userId == null ? "空" : userId) + "，标题:" + (title == null ? "空" : title) + "，tags:" + (tags == null ? "空" : tags) + "，内容:" + (content == null ? "空" : content) + "，分类id:" + (categoryId == null ? "空" : categoryId) + "，发布时间:" + (postTime == null ? "空" : DateUtil.format(postTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，发布ip:" + (ipAddress == null ? "空" : ipAddress) + "，点赞数:" + (likeCount == null ? "空" : likeCount) + "，评论数:" + (commentCount == null ? "空" : commentCount)+"，heat:"+(heat == null ? "空" : heat);
	}
}
