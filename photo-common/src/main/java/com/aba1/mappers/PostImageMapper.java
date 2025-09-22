package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 数据库操作接口
 */
public interface PostImageMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据ImageId更新
     */
    Integer updateByImageId(@Param("bean") T t, @Param("imageId") Integer imageId);


    /**
     * 根据ImageId删除
     */
    Integer deleteByImageId(@Param("imageId") Integer imageId);


    /**
     * 根据ImageId获取对象
     */
    T selectByImageId(@Param("imageId") Integer imageId);


    Integer deletePostImageByPostId(Integer postId);

    List<T> selectPostImageListByPostId(Integer postId);
}
