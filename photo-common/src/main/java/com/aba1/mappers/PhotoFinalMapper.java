package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 数据库操作接口
 */
public interface PhotoFinalMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据PhotoId更新
     */
    Integer updateByPhotoId(@Param("bean") T t, @Param("photoId") Integer photoId);


    /**
     * 根据PhotoId删除
     */
    Integer deleteByPhotoId(@Param("photoId") Integer photoId);


    /**
     * 根据PhotoId获取对象
     */
    T selectByPhotoId(@Param("photoId") Integer photoId);


}
