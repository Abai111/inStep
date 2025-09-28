package com.aba1.service;

import com.aba1.entity.po.FormulaParams;
import com.aba1.entity.query.FormulaParamsQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 公式参数表 业务接口
 */
public interface FormulaParamsService {

    /**
     * 根据条件查询列表
     */
    List<FormulaParams> findListByParam(FormulaParamsQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(FormulaParamsQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<FormulaParams> findListByPage(FormulaParamsQuery param);

    /**
     * 新增
     */
    Integer add(FormulaParams bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<FormulaParams> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<FormulaParams> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(FormulaParams bean, FormulaParamsQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(FormulaParamsQuery param);

    /**
     * 根据Id查询对象
     */
    FormulaParams getFormulaParamsById(Long id);


    /**
     * 根据Id修改
     */
    Integer updateFormulaParamsById(FormulaParams bean, Long id);


    /**
     * 根据Id删除
     */
    Integer deleteFormulaParamsById(Long id);

}