package com.aba1.entity.query;

/**
 * 用户行为 点赞、评论参数
 */
public class UserActionQuery extends BaseParam {


    /**
     * 自增ID
     */
    private Integer actionId;

    /**
     * 帖子ID
     */
    private String postId;

    private String postIdFuzzy;

    /**
     * 帖子用户ID
     */
    private String postUserId;

    private String postUserIdFuzzy;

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

    private String userIdFuzzy;

    /**
     * 操作时间
     */
    private String actionTime;

    private String actionTimeStart;

    private String actionTimeEnd;

    private Integer[] actionTypeArray;

    public Integer[] getActionTypeArray() {
        return actionTypeArray;
    }

    public void setActionTypeArray(Integer[] actionTypeArray) {
        this.actionTypeArray = actionTypeArray;
    }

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

    public String getPostIdFuzzy() {
        return this.postIdFuzzy;
    }

    public void setPostIdFuzzy(String postIdFuzzy) {
        this.postIdFuzzy = postIdFuzzy;
    }

    public String getPostUserId() {
        return this.postUserId;
    }

    public void setPostUserId(String postUserId) {
        this.postUserId = postUserId;
    }

    public String getPostUserIdFuzzy() {
        return this.postUserIdFuzzy;
    }

    public void setPostUserIdFuzzy(String postUserIdFuzzy) {
        this.postUserIdFuzzy = postUserIdFuzzy;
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

    public String getUserIdFuzzy() {
        return this.userIdFuzzy;
    }

    public void setUserIdFuzzy(String userIdFuzzy) {
        this.userIdFuzzy = userIdFuzzy;
    }

    public String getActionTime() {
        return this.actionTime;
    }

    public void setActionTime(String actionTime) {
        this.actionTime = actionTime;
    }

    public String getActionTimeStart() {
        return this.actionTimeStart;
    }

    public void setActionTimeStart(String actionTimeStart) {
        this.actionTimeStart = actionTimeStart;
    }

    public String getActionTimeEnd() {
        return this.actionTimeEnd;
    }

    public void setActionTimeEnd(String actionTimeEnd) {
        this.actionTimeEnd = actionTimeEnd;
    }

}
