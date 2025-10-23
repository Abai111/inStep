package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论表 数据库操作接口
 */
public interface CommentInfoMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据CommentId更新
     */
    Integer updateByCommentId(@Param("bean") T t, @Param("commentId") Integer commentId);


    /**
     * 根据CommentId删除
     */
    Integer deleteByCommentId(@Param("commentId") Integer commentId);


    /**
     * 根据CommentId获取对象
     */
    T selectByCommentId(@Param("commentId") Integer commentId);


    void updateCountInfo(@Param("commentId") Integer commentId,
                         @Param("field") String field, @Param("changeCount") Integer changeCount,
                         @Param("opposeField") String opposeField, @Param("opposeChangeCount") Integer opposeChangeCount);

    List<T> selectListWithChildren(@Param("query") P p);

    /**
     * 查询子评论
     */
    List<T> selectChildComment(@Param("commentId") Integer commentId);

    /**
     * 分页查询子评论
     */
    List<T> selectChildCommentByPage(@Param("commentId") Integer commentId,
                                     @Param("start") Integer start, 
                                     @Param("limit") Integer limit);

    /**
     * 查询子评论总数
     */
    Integer selectChildCommentCount(@Param("commentId") Integer commentId);
}
