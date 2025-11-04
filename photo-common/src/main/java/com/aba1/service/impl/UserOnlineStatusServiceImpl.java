package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.UserOnlineStatus;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserOnlineStatusQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.UserOnlineStatusMapper;
import com.aba1.service.UserOnlineStatusService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 用户在线状态表 业务接口实现
 */
@Service("userOnlineStatusService")
public class UserOnlineStatusServiceImpl implements UserOnlineStatusService {

    @Resource
    private UserOnlineStatusMapper<UserOnlineStatus, UserOnlineStatusQuery> userOnlineStatusMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<UserOnlineStatus> findListByParam(UserOnlineStatusQuery param) {
        return this.userOnlineStatusMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(UserOnlineStatusQuery param) {
        return this.userOnlineStatusMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<UserOnlineStatus> findListByPage(UserOnlineStatusQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<UserOnlineStatus> list = this.findListByParam(param);
        PaginationResultVO<UserOnlineStatus> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(UserOnlineStatus bean) {
        return this.userOnlineStatusMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<UserOnlineStatus> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userOnlineStatusMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<UserOnlineStatus> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userOnlineStatusMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(UserOnlineStatus bean, UserOnlineStatusQuery param) {
        StringTools.checkParam(param);
        return this.userOnlineStatusMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(UserOnlineStatusQuery param) {
        StringTools.checkParam(param);
        return this.userOnlineStatusMapper.deleteByParam(param);
    }

    /**
     * 根据UserId获取对象
     */
    @Override
    public UserOnlineStatus getUserOnlineStatusByUserId(Integer userId) {
        return this.userOnlineStatusMapper.selectByUserId(userId);
    }

    /**
     * 根据UserId修改
     */
    @Override
    public Integer updateUserOnlineStatusByUserId(UserOnlineStatus bean, Integer userId) {
        return this.userOnlineStatusMapper.updateByUserId(bean, userId);
    }

    /**
     * 根据UserId删除
     */
    @Override
    public Integer deleteUserOnlineStatusByUserId(Integer userId) {
        return this.userOnlineStatusMapper.deleteByUserId(userId);
    }
}