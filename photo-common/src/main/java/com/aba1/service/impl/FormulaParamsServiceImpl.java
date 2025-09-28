package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.FormulaParams;
import com.aba1.entity.query.FormulaParamsQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.FormulaParamsMapper;
import com.aba1.service.FormulaParamsService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 公式参数表 业务接口实现
 */
@Service("formulaParamsService")
public class FormulaParamsServiceImpl implements FormulaParamsService {

    @Resource
    private FormulaParamsMapper<FormulaParams, FormulaParamsQuery> formulaParamsMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<FormulaParams> findListByParam(FormulaParamsQuery param) {
        return this.formulaParamsMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(FormulaParamsQuery param) {
        return this.formulaParamsMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<FormulaParams> findListByPage(FormulaParamsQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<FormulaParams> list = this.findListByParam(param);
        PaginationResultVO<FormulaParams> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(FormulaParams bean) {
        checkParam(bean);
        return this.formulaParamsMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<FormulaParams> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.formulaParamsMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<FormulaParams> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.formulaParamsMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(FormulaParams bean, FormulaParamsQuery param) {
        StringTools.checkParam(param);
        return this.formulaParamsMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(FormulaParamsQuery param) {
        StringTools.checkParam(param);
        return this.formulaParamsMapper.deleteByParam(param);
    }

    /**
     * 根据Id获取对象
     */
    @Override
    public FormulaParams getFormulaParamsById(Long id) {
        return this.formulaParamsMapper.selectById(id);
    }

    /**
     * 根据Id修改
     */
    @Override
    public Integer updateFormulaParamsById(FormulaParams bean, Long id) {
        return this.formulaParamsMapper.updateById(bean, id);
    }

    /**
     * 根据Id删除
     */
    @Override
    public Integer deleteFormulaParamsById(Long id) {
        return this.formulaParamsMapper.deleteById(id);
    }

    /**
     * 校验参数合法性
     */
    public void checkParam(FormulaParams param) {
        validateParam(param);
    }

    private void validateParam(FormulaParams param) {
        if (param.getParamKey() == null || param.getParamKey().isEmpty()) {
            throw new BusinessException("参数值不能为空");
        }
        //校验参数值是否存在
        FormulaParamsQuery query = new FormulaParamsQuery();
        query.setParamKey(param.getParamKey());
        //从数据库中查找
        if (this.formulaParamsMapper.selectCount(query) > 0) {
            throw new BusinessException("参数值已存在");
        }
    }
}