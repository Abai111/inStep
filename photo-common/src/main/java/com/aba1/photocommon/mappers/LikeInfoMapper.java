package com.aba1.photocommon.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 点赞表 数据库操作接口
 */
public interface LikeInfoMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据LikeId更新
     */
    Integer updateByLikeId(@Param("bean") T t, @Param("likeId") Integer likeId);


    /**
     * 根据LikeId删除
     */
    Integer deleteByLikeId(@Param("likeId") Integer likeId);


    /**
     * 根据LikeId获取对象
     */
    T selectByLikeId(@Param("likeId") Integer likeId);


}
