package com.aba1.entity.query;

import java.math.BigDecimal;


/**
 * 帖子表参数
 */
public class PostInfoQuery extends BaseParam {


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
	 * 发布时间
	 */
	private String postTime;

	private String postTimeStart;

	private String postTimeEnd;

	/**
	 * 发布ip
	 */
	private String ipAddress;

	private String ipAddressFuzzy;

	/**
	 * 点赞数
	 */
	private Integer likeCount;

	/**
	 * 评论数
	 */
	private Integer commentCount;

	/**
	 *
	 */
	private BigDecimal heat;

	/**
	 * 用户id列表
	 */
	private String userIdIn;

	public String getUserIdIn() {
		return userIdIn;
	}

	public void setUserIdIn(String userIdIn) {
		this.userIdIn = userIdIn;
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

	public void setTagsFuzzy(String tagsFuzzy) {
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

	public String getPostTime() {
		return this.postTime;
	}

	public void setPostTime(String postTime) {
		this.postTime = postTime;
	}

	public String getPostTimeStart() {
		return this.postTimeStart;
	}

	public void setPostTimeStart(String postTimeStart) {
		this.postTimeStart = postTimeStart;
	}

	public String getPostTimeEnd() {
		return this.postTimeEnd;
	}

	public void setPostTimeEnd(String postTimeEnd) {
		this.postTimeEnd = postTimeEnd;
	}

	public String getIpAddress() {
		return this.ipAddress;
	}

	public void setIpAddress(String ipAddress){
		this.ipAddress = ipAddress;
	}

	public String getIpAddressFuzzy(){
		return this.ipAddressFuzzy;
	}

	public void setIpAddressFuzzy(String ipAddressFuzzy) {
		this.ipAddressFuzzy = ipAddressFuzzy;
	}

	public Integer getLikeCount() {
		return this.likeCount;
	}

	public void setLikeCount(Integer likeCount){
		this.likeCount = likeCount;
	}

	public Integer getCommentCount() {
		return this.commentCount;
	}

	public void setCommentCount(Integer commentCount) {
		this.commentCount = commentCount;
	}

	public BigDecimal getHeat(){
		return this.heat;
	}

	public void setHeat(BigDecimal heat) {
		this.heat = heat;
	}

}
