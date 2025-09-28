package com.aba1.service;

import com.aba1.entity.po.BaseConfig;
import com.aba1.entity.query.BaseConfigQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 基础配置表 业务接口
 */
public interface BaseConfigService {

    /**
     * 根据条件查询列表
     */
    List<BaseConfig> findListByParam(BaseConfigQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(BaseConfigQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<BaseConfig> findListByPage(BaseConfigQuery param);

    /**
     * 新增
     */
    Integer add(BaseConfig bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<BaseConfig> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<BaseConfig> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(BaseConfig bean, BaseConfigQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(BaseConfigQuery param);

    /**
     * 根据Id查询对象
     */
    BaseConfig getBaseConfigById(Long id);


    /**
     * 根据Id修改
     */
    Integer updateBaseConfigById(BaseConfig bean, Long id);


    /**
     * 根据Id删除
     */
    Integer deleteBaseConfigById(Long id);


    /**
     * 根据ConfigKey查询对象
     */
    BaseConfig getBaseConfigByConfigKey(String configKey);


    /**
     * 根据ConfigKey修改
     */
    Integer updateBaseConfigByConfigKey(BaseConfig bean, String configKey);


    /**
     * 根据ConfigKey删除
     */
    Integer deleteBaseConfigByConfigKey(String configKey);

}