package com.aba1.entity.po;

import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 用户行为 点赞、评论
 */
public class UserAction implements Serializable {


    /**
     * 自增ID
     */
    private Integer actionId;

    /**
     * 帖子ID
     */
    private String postId;

    /**
     * 帖子用户ID
     */
    private String postUserId;

    /**
     * 评论ID
     */
    private Integer commentId;

    /**
     * 0:评论喜欢点赞 1:讨厌评论 2:帖子点赞 3:帖子收藏
     */
    private Integer actionType;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actionTime;

    public Integer getActionId() {
        return this.actionId;
    }

    public void setActionId(Integer actionId) {
        this.actionId = actionId;
    }

    public String getPostId() {
        return this.postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getPostUserId() {
        return this.postUserId;
    }

    public void setPostUserId(String postUserId) {
        this.postUserId = postUserId;
    }

    public Integer getCommentId() {
        return this.commentId;
    }

    public void setCommentId(Integer commentId) {
        this.commentId = commentId;
    }

    public Integer getActionType() {
        return this.actionType;
    }

    public void setActionType(Integer actionType) {
        this.actionType = actionType;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Date getActionTime() {
        return this.actionTime;
    }

    public void setActionTime(Date actionTime) {
        this.actionTime = actionTime;
    }

    @Override
    public String toString() {
        return "自增ID:" + (actionId == null ? "空" : actionId) + "，帖子ID:" + (postId == null ? "空" : postId) + "，帖子用户ID:" + (postUserId == null ? "空" : postUserId) + "，评论ID:" + (commentId == null ? "空" : commentId) + "，0:评论喜欢点赞 1:讨厌评论 2:帖子点赞 3:帖子收藏 :" + (actionType == null ? "空" : actionType) + "，用户ID:" + (userId == null ? "空" : userId) + "，操作时间:" + (actionTime == null ? "空" : DateUtil.format(actionTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
    }
}
