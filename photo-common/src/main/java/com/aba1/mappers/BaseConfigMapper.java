package com.aba1.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 基础配置表 数据库操作接口
 */
public interface BaseConfigMapper<T, P> extends BaseMapper<T, P> {

    /**
     * 根据Id更新
     */
    Integer updateById(@Param("bean") T t, @Param("id") Long id);


    /**
     * 根据Id删除
     */
    Integer deleteById(@Param("id") Long id);


    /**
     * 根据Id获取对象
     */
    T selectById(@Param("id") Long id);


    /**
     * 根据ConfigKey更新
     */
    Integer updateByConfigKey(@Param("bean") T t, @Param("configKey") String configKey);


    /**
     * 根据ConfigKey删除
     */
    Integer deleteByConfigKey(@Param("configKey") String configKey);


    /**
     * 根据ConfigKey获取对象
     */
    T selectByConfigKey(@Param("configKey") String configKey);


}
