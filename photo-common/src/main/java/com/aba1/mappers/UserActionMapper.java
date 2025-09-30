package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 用户行为 点赞、评论 数据库操作接口
 */
public interface UserActionMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据ActionId更新
     */
    Integer updateByActionId(@Param("bean") T t, @Param("actionId") Integer actionId);


    /**
     * 根据ActionId删除
     */
    Integer deleteByActionId(@Param("actionId") Integer actionId);


    /**
     * 根据ActionId获取对象
     */
    T selectByActionId(@Param("actionId") Integer actionId);


    /**
     * 根据PostIdAndCommentIdAndActionTypeAndUserId更新
     */
    Integer updateByPostIdAndCommentIdAndActionTypeAndUserId(@Param("bean") T t, @Param("postId") String postId, @Param("commentId") Integer commentId, @Param("actionType") Integer actionType, @Param("userId") String userId);


    /**
     * 根据PostIdAndCommentIdAndActionTypeAndUserId删除
     */
    Integer deleteByPostIdAndCommentIdAndActionTypeAndUserId(@Param("postId") String postId, @Param("commentId") Integer commentId, @Param("actionType") Integer actionType, @Param("userId") String userId);


    /**
     * 根据PostIdAndCommentIdAndActionTypeAndUserId获取对象
     */
    T selectByPostIdAndCommentIdAndActionTypeAndUserId(@Param("postId") String postId, @Param("commentId") Integer commentId, @Param("actionType") Integer actionType, @Param("userId") String userId);


}
