package com.aba1.service;

import com.aba1.entity.po.SensitiveWords;
import com.aba1.entity.query.SensitiveWordsQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 敏感词表 业务接口
 */
public interface SensitiveWordsService {

    /**
     * 根据条件查询列表
     */
    List<SensitiveWords> findListByParam(SensitiveWordsQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(SensitiveWordsQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<SensitiveWords> findListByPage(SensitiveWordsQuery param);

    /**
     * 新增
     */
    Integer add(SensitiveWords bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<SensitiveWords> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<SensitiveWords> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(SensitiveWords bean, SensitiveWordsQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(SensitiveWordsQuery param);

    /**
     * 根据Id查询对象
     */
    SensitiveWords getSensitiveWordsById(Long id);


    /**
     * 根据Id修改
     */
    Integer updateSensitiveWordsById(SensitiveWords bean, Long id);


    /**
     * 根据Id删除
     */
    Integer deleteSensitiveWordsById(Long id);

}