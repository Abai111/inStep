package com.aba1.photocommon.entity.po;

import java.io.Serializable;


/**
 * 收藏表
 */
public class CollectInfo implements Serializable {


    /**
     * 收藏id
     */
    private Integer collectId;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 帖子id
     */
    private Integer postId;

    public Integer getCollectId() {
        return this.collectId;
    }

    public void setCollectId(Integer collectId) {
        this.collectId = collectId;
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

    @Override
    public String toString() {
        return "收藏id:" + (collectId == null ? "空" : collectId) + "，用户id:" + (userId == null ? "空" : userId) + "，帖子id:" + (postId == null ? "空" : postId);
    }
}
