package com.aba1.photocommon.entity.po;

import java.io.Serializable;


/**
 * 点赞表
 */
public class LikeInfo implements Serializable {


    /**
     * 点赞id
     */
    private Integer likeId;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 帖子id
     */
    private Integer postId;

    /**
     * 评论id
     */
    private Integer commentId;

    public Integer getLikeId() {
        return this.likeId;
    }

    public void setLikeId(Integer likeId) {
        this.likeId = likeId;
    }

    public Integer getUserId() {
        return this.userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getPostId() {
        return this.postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public Integer getCommentId() {
        return this.commentId;
    }

    public void setCommentId(Integer commentId) {
        this.commentId = commentId;
    }

    @Override
    public String toString() {
        return "点赞id:" + (likeId == null ? "空" : likeId) + "，用户id:" + (userId == null ? "空" : userId) + "，帖子id:" + (postId == null ? "空" : postId) + "，评论id:" + (commentId == null ? "空" : commentId);
    }
}
