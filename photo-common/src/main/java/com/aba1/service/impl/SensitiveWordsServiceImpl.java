package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.SensitiveWords;
import com.aba1.entity.query.SensitiveWordsQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.SensitiveWordsMapper;
import com.aba1.service.SensitiveWordsService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 敏感词表 业务接口实现
 */
@Service("sensitiveWordsService")
public class SensitiveWordsServiceImpl implements SensitiveWordsService {

    @Resource
    private SensitiveWordsMapper<SensitiveWords, SensitiveWordsQuery> sensitiveWordsMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<SensitiveWords> findListByParam(SensitiveWordsQuery param) {
        return this.sensitiveWordsMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(SensitiveWordsQuery param) {
        return this.sensitiveWordsMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<SensitiveWords> findListByPage(SensitiveWordsQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<SensitiveWords> list = this.findListByParam(param);
        PaginationResultVO<SensitiveWords> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(SensitiveWords bean) {
        return this.sensitiveWordsMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<SensitiveWords> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.sensitiveWordsMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<SensitiveWords> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.sensitiveWordsMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(SensitiveWords bean, SensitiveWordsQuery param) {
        StringTools.checkParam(param);
        return this.sensitiveWordsMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(SensitiveWordsQuery param) {
        StringTools.checkParam(param);
        return this.sensitiveWordsMapper.deleteByParam(param);
    }

    /**
     * 根据Id获取对象
     */
    @Override
    public SensitiveWords getSensitiveWordsById(Long id) {
        return this.sensitiveWordsMapper.selectById(id);
    }

    /**
     * 根据Id修改
     */
    @Override
    public Integer updateSensitiveWordsById(SensitiveWords bean, Long id) {
        return this.sensitiveWordsMapper.updateById(bean, id);
    }

    /**
     * 根据Id删除
     */
    @Override
    public Integer deleteSensitiveWordsById(Long id) {
        return this.sensitiveWordsMapper.deleteById(id);
    }
}