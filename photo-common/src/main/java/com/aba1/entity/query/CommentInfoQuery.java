package com.aba1.entity.query;

import java.math.BigDecimal;


/**
 * 评论表参数
 */
public class CommentInfoQuery extends BaseParam {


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

	private String contentFuzzy;

	/**
	 * 图片
	 */
	private String image;

	private String imageFuzzy;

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
	private String postTime;

	private String postTimeStart;

	private String postTimeEnd;

	/**
	 * 热度值
	 */
	private BigDecimal heat;

	/**
	 * 是否查询子评论
	 */
	private Boolean loadChildComment;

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

	public Boolean getLoadChildComment() {
		return loadChildComment;
	}

	public void setLoadChildComment(Boolean loadChildComment) {
		this.loadChildComment = loadChildComment;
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

	public Integer getUserId() {
		return this.userId;
	}

	public void setUserId(Integer userId){
		this.userId = userId;
	}

	public Integer getReplyUserId() {
		return this.replyUserId;
	}

	public void setReplyUserId(Integer replyUserId){
		this.replyUserId = replyUserId;
	}

	public Integer getPostId(){
		return this.postId;
	}

	public void setPostId(Integer postId) {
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

	public String getContentFuzzy() {
		return this.contentFuzzy;
	}

	public void setContentFuzzy(String contentFuzzy){
		this.contentFuzzy = contentFuzzy;
	}

	public String getImage() {
		return this.image;
	}

	public void setImage(String image){
		this.image = image;
	}

	public String getImageFuzzy() {
		return this.imageFuzzy;
	}

	public void setImageFuzzy(String imageFuzzy){
		this.imageFuzzy = imageFuzzy;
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

	public void setHeat(BigDecimal heat) {
		this.heat = heat;
	}

	public BigDecimal getHeat(){
		return this.heat;
	}

}
