package com.aba1.service;

import com.aba1.entity.po.SystemNotification;
import com.aba1.entity.query.SystemNotificationQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 实时消息表 业务接口
 */
public interface SystemNotificationService {

    /**
     * 根据条件查询列表
     */
    List<SystemNotification> findListByParam(SystemNotificationQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(SystemNotificationQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<SystemNotification> findListByPage(SystemNotificationQuery param);

    /**
     * 新增
     */
    Integer add(SystemNotification bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<SystemNotification> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<SystemNotification> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(SystemNotification bean, SystemNotificationQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(SystemNotificationQuery param);

    /**
     * 根据MessageId查询对象
     */
    SystemNotification getSystemNotificationByMessageId(Integer messageId);


    /**
     * 根据MessageId修改
     */
    Integer updateSystemNotificationByMessageId(SystemNotification bean, Integer messageId);


    /**
     * 根据MessageId删除
     */
    Integer deleteSystemNotificationByMessageId(Integer messageId);

}