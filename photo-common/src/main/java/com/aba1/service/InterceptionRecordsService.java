package com.aba1.service;

import com.aba1.entity.po.InterceptionRecords;
import com.aba1.entity.query.InterceptionRecordsQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 拦截记录表 业务接口
 */
public interface InterceptionRecordsService {

    /**
     * 根据条件查询列表
     */
    List<InterceptionRecords> findListByParam(InterceptionRecordsQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(InterceptionRecordsQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<InterceptionRecords> findListByPage(InterceptionRecordsQuery param);

    /**
     * 新增
     */
    Integer add(InterceptionRecords bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<InterceptionRecords> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<InterceptionRecords> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(InterceptionRecords bean, InterceptionRecordsQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(InterceptionRecordsQuery param);

    /**
     * 根据Id查询对象
     */
    InterceptionRecords getInterceptionRecordsById(Long id);


    /**
     * 根据Id修改
     */
    Integer updateInterceptionRecordsById(InterceptionRecords bean, Long id);


    /**
     * 根据Id删除
     */
    Integer deleteInterceptionRecordsById(Long id);

}