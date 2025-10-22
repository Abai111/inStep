package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


/**
 * 评论表
 */
public class CommentInfo implements Serializable {


	/**
	 * 评论id
	 */
	private Integer commentId;

	/**
	 * 父评论id
	 */
	private Integer parentId;

	/**
	 * 用户id
	 */
	private Integer userId;

	/**
	 * 回复用户id
	 */
	private Integer replyUserId;

	/**
	 * 帖子id
	 */
	private Integer postId;

	/**
	 * 帖子用户id
	 */
	private Integer postUserId;

	/**
	 * 内容
	 */
	private String content;

	/**
	 * 图片
	 */
	private String image;

	/**
	 * 点赞数
	 */
	private Integer likeCount;

	/**
	 * 讨厌数
	 */
	private Integer hateCount;

	/**
	 * 发布时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date postTime;

	/**
	 * 热度值
	 */
	private BigDecimal heat;

	private List<CommentInfo> children;

	/**
	 * 子评论总数
	 */
	private Integer childCommentCount;

	/**
	 * 子评论首次加载数量
	 */
	private Integer childCommentFirstLoadCount;

	/**
	 * 子评论每次加载数量
	 */
	private Integer childCommentLoadCount;

	/**
	 * 子评论当前加载页数
	 */
	private Integer childCommentPageNo;

	private String nickName;

	private String avatar;

	private String replyNickName;

	private String replyAvatar;

	public List<CommentInfo> getChildren() {
		return children;
	}

	public void setChildren(List<CommentInfo> children) {
		this.children = children;
	}

	public Integer getChildCommentCount() {
		return childCommentCount;
	}

	public void setChildCommentCount(Integer childCommentCount) {
		this.childCommentCount = childCommentCount;
	}

	public Integer getChildCommentFirstLoadCount() {
		return childCommentFirstLoadCount;
	}

	public void setChildCommentFirstLoadCount(Integer childCommentFirstLoadCount) {
		this.childCommentFirstLoadCount = childCommentFirstLoadCount;
	}

	public Integer getChildCommentLoadCount() {
		return childCommentLoadCount;
	}

	public void setChildCommentLoadCount(Integer childCommentLoadCount) {
		this.childCommentLoadCount = childCommentLoadCount;
	}

	public Integer getChildCommentPageNo() {
		return childCommentPageNo;
	}

	public void setChildCommentPageNo(Integer childCommentPageNo) {
		this.childCommentPageNo = childCommentPageNo;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public String getReplyNickName() {
		return replyNickName;
	}

	public void setReplyNickName(String replyNickName) {
		this.replyNickName = replyNickName;
	}

	public String getReplyAvatar() {
		return replyAvatar;
	}

	public void setReplyAvatar(String replyAvatar) {
		this.replyAvatar = replyAvatar;
	}

	public Integer getCommentId() {
		return this.commentId;
	}

	public void setCommentId(Integer commentId){
		this.commentId = commentId;
	}

	public Integer getParentId(){
		return this.parentId;
	}

	public void setParentId(Integer parentId) {
		this.parentId = parentId;
	}

	public Integer getUserId(){
		return this.userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getReplyUserId() {
		return this.replyUserId;
	}

	public void setReplyUserId(Integer replyUserId){
		this.replyUserId = replyUserId;
	}

	public Integer getPostId() {
		return this.postId;
	}

	public void setPostId(Integer postId){
		this.postId = postId;
	}

	public Integer getPostUserId() {
		return this.postUserId;
	}

	public void setPostUserId(Integer postUserId) {
		this.postUserId = postUserId;
	}

	public void setContent(String content){
		this.content = content;
	}

	public String getContent() {
		return this.content;
	}

	public String getImage(){
		return this.image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public Integer getLikeCount(){
		return this.likeCount;
	}

	public void setLikeCount(Integer likeCount) {
		this.likeCount = likeCount;
	}

	public Integer getHateCount() {
		return this.hateCount;
	}

	public void setHateCount(Integer hateCount) {
		this.hateCount = hateCount;
	}

	public Date getPostTime() {
		return this.postTime;
	}

	public void setPostTime(Date postTime) {
		this.postTime = postTime;
	}

	public BigDecimal getHeat(){
		return this.heat;
	}

	public void setHeat(BigDecimal heat) {
		this.heat = heat;
	}

	@Override
	public String toString() {
		return "评论id:" + (commentId == null ? "空" : commentId) + "，父评论id:" + (parentId == null ? "空" : parentId) + "，用户id:" + (userId == null ? "空" : userId) + "，回复用户id:" + (replyUserId == null ? "空" : replyUserId) + "，帖子id:" + (postId == null ? "空" : postId) + "，帖子用户id:" + (postUserId == null ? "空" : postUserId) + "，内容:" + (content == null ? "空" : content) + "，图片:" + (image == null ? "空" : image) + "，点赞数:" + (likeCount == null ? "空" : likeCount) + "，讨厌数:" + (hateCount == null ? "空" : hateCount) + "，发布时间:" + (postTime == null ? "空" : DateUtil.format(postTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern())) + "，热度值:" + (heat == null ? "空" : heat);
	}
}
