package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.InterceptionRecords;
import com.aba1.entity.query.InterceptionRecordsQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.InterceptionRecordsMapper;
import com.aba1.service.InterceptionRecordsService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 拦截记录表 业务接口实现
 */
@Service("interceptionRecordsService")
public class InterceptionRecordsServiceImpl implements InterceptionRecordsService {

    @Resource
    private InterceptionRecordsMapper<InterceptionRecords, InterceptionRecordsQuery> interceptionRecordsMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<InterceptionRecords> findListByParam(InterceptionRecordsQuery param) {
        return this.interceptionRecordsMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(InterceptionRecordsQuery param) {
        return this.interceptionRecordsMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<InterceptionRecords> findListByPage(InterceptionRecordsQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<InterceptionRecords> list = this.findListByParam(param);
        PaginationResultVO<InterceptionRecords> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(InterceptionRecords bean) {
        return this.interceptionRecordsMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<InterceptionRecords> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.interceptionRecordsMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<InterceptionRecords> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.interceptionRecordsMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(InterceptionRecords bean, InterceptionRecordsQuery param) {
        StringTools.checkParam(param);
        return this.interceptionRecordsMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(InterceptionRecordsQuery param) {
        StringTools.checkParam(param);
        return this.interceptionRecordsMapper.deleteByParam(param);
    }

    /**
     * 根据Id获取对象
     */
    @Override
    public InterceptionRecords getInterceptionRecordsById(Long id) {
        return this.interceptionRecordsMapper.selectById(id);
    }

    /**
     * 根据Id修改
     */
    @Override
    public Integer updateInterceptionRecordsById(InterceptionRecords bean, Long id) {
        return this.interceptionRecordsMapper.updateById(bean, id);
    }

    /**
     * 根据Id删除
     */
    @Override
    public Integer deleteInterceptionRecordsById(Long id) {
        return this.interceptionRecordsMapper.deleteById(id);
    }
}