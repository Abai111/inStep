package com.aba1.photocommon.entity.po;

import java.io.Serializable;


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

    public Integer getCommentId() {
        return this.commentId;
    }

    public void setCommentId(Integer commentId) {
        this.commentId = commentId;
    }

    public Integer getParentId() {
        return this.parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public Integer getUserId() {
        return this.userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getReplyUserId() {
        return this.replyUserId;
    }

    public void setReplyUserId(Integer replyUserId) {
        this.replyUserId = replyUserId;
    }

    public Integer getPostId() {
        return this.postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Integer getLikeCount() {
        return this.likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    @Override
    public String toString() {
        return "评论id:" + (commentId == null ? "空" : commentId) + "，父评论id:" + (parentId == null ? "空" : parentId) + "，用户id:" + (userId == null ? "空" : userId) + "，回复用户id:" + (replyUserId == null ? "空" : replyUserId) + "，帖子id:" + (postId == null ? "空" : postId) + "，内容:" + (content == null ? "空" : content) + "，图片:" + (image == null ? "空" : image) + "，点赞数:" + (likeCount == null ? "空" : likeCount);
    }
}
