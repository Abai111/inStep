package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.SystemNotification;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.SystemNotificationQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.SystemNotificationMapper;
import com.aba1.service.SystemNotificationService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 实时消息表 业务接口实现
 */
@Service("systemNotificationService")
public class SystemNotificationServiceImpl implements SystemNotificationService {

    @Resource
    private SystemNotificationMapper<SystemNotification, SystemNotificationQuery> systemNotificationMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<SystemNotification> findListByParam(SystemNotificationQuery param) {
        return this.systemNotificationMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(SystemNotificationQuery param) {
        return this.systemNotificationMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<SystemNotification> findListByPage(SystemNotificationQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<SystemNotification> list = this.findListByParam(param);
        PaginationResultVO<SystemNotification> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(SystemNotification bean) {
        return this.systemNotificationMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<SystemNotification> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.systemNotificationMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<SystemNotification> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.systemNotificationMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(SystemNotification bean, SystemNotificationQuery param) {
        StringTools.checkParam(param);
        return this.systemNotificationMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(SystemNotificationQuery param) {
        StringTools.checkParam(param);
        return this.systemNotificationMapper.deleteByParam(param);
    }

    /**
     * 根据MessageId获取对象
     */
    @Override
    public SystemNotification getSystemNotificationByMessageId(Integer messageId) {
        return this.systemNotificationMapper.selectByMessageId(messageId);
    }

    /**
     * 根据MessageId修改
     */
    @Override
    public Integer updateSystemNotificationByMessageId(SystemNotification bean, Integer messageId) {
        return this.systemNotificationMapper.updateByMessageId(bean, messageId);
    }

    /**
     * 根据MessageId删除
     */
    @Override
    public Integer deleteSystemNotificationByMessageId(Integer messageId) {
        return this.systemNotificationMapper.deleteByMessageId(messageId);
    }
}