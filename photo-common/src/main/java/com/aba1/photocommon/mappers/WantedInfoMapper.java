package com.aba1.photocommon.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 需求招募表 数据库操作接口
 */
public interface WantedInfoMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据WantedId更新
     */
    Integer updateByWantedId(@Param("bean") T t, @Param("wantedId") Integer wantedId);


    /**
     * 根据WantedId删除
     */
    Integer deleteByWantedId(@Param("wantedId") Integer wantedId);


    /**
     * 根据WantedId获取对象
     */
    T selectByWantedId(@Param("wantedId") Integer wantedId);


}
