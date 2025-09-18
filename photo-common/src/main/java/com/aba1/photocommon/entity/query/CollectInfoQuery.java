package com.aba1.photocommon.entity.query;


/**
 * 收藏表参数
 */
public class CollectInfoQuery extends BaseParam {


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

}
