package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.enums.ResponseCodeEnum;
import com.aba1.entity.po.UserFocus;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserFocusQuery;
import com.aba1.entity.query.UserInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.UserFocusMapper;
import com.aba1.mappers.UserInfoMapper;
import com.aba1.service.UserFocusService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 业务接口实现
 */
@Service("userFocusService")
public class UserFocusServiceImpl implements UserFocusService {

    @Resource
    private UserFocusMapper<UserFocus, UserFocusQuery> userFocusMapper;

    @Resource
    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

    @Resource
    private SystemNotificationHelper systemNotificationHelper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<UserFocus> findListByParam(UserFocusQuery param) {
        return this.userFocusMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(UserFocusQuery param) {
        return this.userFocusMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<UserFocus> findListByPage(UserFocusQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<UserFocus> list = this.findListByParam(param);
        PaginationResultVO<UserFocus> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(UserFocus bean) {
        return this.userFocusMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<UserFocus> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userFocusMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<UserFocus> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userFocusMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(UserFocus bean, UserFocusQuery param) {
        StringTools.checkParam(param);
        return this.userFocusMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(UserFocusQuery param) {
        StringTools.checkParam(param);
        return this.userFocusMapper.deleteByParam(param);
    }

    /**
     * 根据UserIdAndFocusUserId获取对象
     */
    @Override
    public UserFocus getUserFocusByUserIdAndFocusUserId(String userId, String focusUserId) {
        return this.userFocusMapper.selectByUserIdAndFocusUserId(userId, focusUserId);
    }

    /**
     * 根据UserIdAndFocusUserId修改
     */
    @Override
    public Integer updateUserFocusByUserIdAndFocusUserId(UserFocus bean, String userId, String focusUserId) {
        return this.userFocusMapper.updateByUserIdAndFocusUserId(bean, userId, focusUserId);
    }

    /**
     * 根据UserIdAndFocusUserId删除
     */
    @Override
    public Integer deleteUserFocusByUserIdAndFocusUserId(String userId, String focusUserId) {
        return this.userFocusMapper.deleteByUserIdAndFocusUserId(userId, focusUserId);
    }

    @Override
    public void focusUser(String userId, String focusUserId) {
        if (userId.equals(focusUserId)) {
            throw new BusinessException("不能对自己进行此操作");
        }
        UserFocus dbInfo = this.userFocusMapper.selectByUserIdAndFocusUserId(userId, focusUserId);
        if (dbInfo != null) {
            return;
        }
        UserInfo userInfo = userInfoMapper.selectByUserId(Integer.valueOf(focusUserId));
        if (userInfo == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        UserFocus focus = new UserFocus();
        focus.setUserId(userId);
        focus.setFocusUserId(focusUserId);
        focus.setFocusTime(new Date());
        this.userFocusMapper.insert(focus);

        // 发送关注通知
        systemNotificationHelper.sendFollowNotification(Integer.valueOf(userId), Integer.valueOf(focusUserId));
    }

    @Override
    public void cancelFocus(String userId, String focusUserId) {
        userFocusMapper.deleteByUserIdAndFocusUserId(userId, focusUserId);
    }

    @Override
    public Boolean isFocus(String userId, String focusUserId) {
        UserFocus dbInfo = this.userFocusMapper.selectByUserIdAndFocusUserId(userId, focusUserId);
        return dbInfo != null;
    }

    @Override
    public Integer getFocusStatus(String userId, String focusUserId) {
        if (userId.equals(focusUserId)) {
            return 0;
        }
        // 确认当前用户是否关注了被关注用户
        UserFocus focus = this.userFocusMapper.selectByUserIdAndFocusUserId(userId, focusUserId);
        boolean hasFocus = (focus != null);

        // 确认被关注用户是否关注当前用户
        UserFocus fan = this.userFocusMapper.selectByUserIdAndFocusUserId(focusUserId, userId);
        boolean isFan = (fan != null);

        if (hasFocus && isFan) {
            return 2; // Mutual
        } else if (hasFocus) {
            return 1; // Followed
        } else if (isFan) {
            return 3; // Fan
        } else {
            return 0; // None
        }
    }

    @Override
    public PaginationResultVO<UserInfo> loadFocusList(String userId, String nickName, Integer pageNo, Integer pageSize, String currentUserId) {
        pageSize = pageSize == null ? PageSize.SIZE15.getSize() : pageSize;
        pageNo = pageNo == null ? 1 : pageNo;
        int count = this.userFocusMapper.selectFocusCount(userId, nickName);
        SimplePage page = new SimplePage(pageNo, count, pageSize);
        List<UserInfo> list = this.userFocusMapper.selectFocusList(userId, nickName, page.getStart(), pageSize, currentUserId);
        PaginationResultVO<UserInfo> result = new PaginationResultVO<>(count, pageSize, pageNo, page.getPageTotal(), list);
        return result;
    }

    @Override
    public PaginationResultVO<UserInfo> loadFansList(String userId, String nickName, Integer pageNo, Integer pageSize, String currentUserId) {
        pageSize = pageSize == null ? PageSize.SIZE15.getSize() : pageSize;
        pageNo = pageNo == null ? 1 : pageNo;
        int count = this.userFocusMapper.selectFansCount(userId, nickName);
        SimplePage page = new SimplePage(pageNo, count, pageSize);
        List<UserInfo> list = this.userFocusMapper.selectFansList(userId, nickName, page.getStart(), pageSize, currentUserId);
        PaginationResultVO<UserInfo> result = new PaginationResultVO<>(count, pageSize, pageNo, page.getPageTotal(), list);
        return result;
    }
}