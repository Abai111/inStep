package com.aba1.service;

import com.aba1.entity.po.UserOnlineStatus;
import com.aba1.entity.query.UserOnlineStatusQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 用户在线状态表 业务接口
 */
public interface UserOnlineStatusService {

    /**
     * 根据条件查询列表
     */
    List<UserOnlineStatus> findListByParam(UserOnlineStatusQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(UserOnlineStatusQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<UserOnlineStatus> findListByPage(UserOnlineStatusQuery param);

    /**
     * 新增
     */
    Integer add(UserOnlineStatus bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<UserOnlineStatus> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<UserOnlineStatus> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(UserOnlineStatus bean, UserOnlineStatusQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(UserOnlineStatusQuery param);

    /**
     * 根据UserId查询对象
     */
    UserOnlineStatus getUserOnlineStatusByUserId(Integer userId);


    /**
     * 根据UserId修改
     */
    Integer updateUserOnlineStatusByUserId(UserOnlineStatus bean, Integer userId);


    /**
     * 根据UserId删除
     */
    Integer deleteUserOnlineStatusByUserId(Integer userId);

}