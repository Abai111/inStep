package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 帖子表 数据库操作接口
 */
public interface PostInfoMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据PostId更新
     */
    Integer updateByPostId(@Param("bean") T t, @Param("postId") Integer postId);


    /**
     * 根据PostId删除
     */
    Integer deleteByPostId(@Param("postId") Integer postId);


    /**
     * 根据PostId获取对象
     */
    T selectByPostId(@Param("postId") Integer postId);


    void updateCountInfo(@Param("postId") String postId, @Param("field") String field, @Param("changeCount") Integer changeCount);

    /**
     * 查询用户收藏的帖子列表
     */
    java.util.List<T> selectCollectedList(@Param("userId") String userId, @Param("start") Integer start, @Param("pageSize") Integer pageSize);

    Integer selectCollectedCount(@Param("userId") String userId);

}
