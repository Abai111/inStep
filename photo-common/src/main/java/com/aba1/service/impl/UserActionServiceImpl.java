package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.UserActionMapper;
import com.aba1.service.UserActionService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 用户行为 点赞、评论 业务接口实现
 */
@Service("userActionService")
public class UserActionServiceImpl implements UserActionService {

    @Resource
    private UserActionMapper<UserAction, UserActionQuery> userActionMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<UserAction> findListByParam(UserActionQuery param) {
        return this.userActionMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(UserActionQuery param) {
        return this.userActionMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<UserAction> findListByPage(UserActionQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<UserAction> list = this.findListByParam(param);
        PaginationResultVO<UserAction> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(UserAction bean) {
        return this.userActionMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<UserAction> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userActionMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<UserAction> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.userActionMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(UserAction bean, UserActionQuery param) {
        StringTools.checkParam(param);
        return this.userActionMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(UserActionQuery param) {
        StringTools.checkParam(param);
        return this.userActionMapper.deleteByParam(param);
    }

    /**
     * 根据ActionId获取对象
     */
    @Override
    public UserAction getUserActionByActionId(Integer actionId) {
        return this.userActionMapper.selectByActionId(actionId);
    }

    /**
     * 根据ActionId修改
     */
    @Override
    public Integer updateUserActionByActionId(UserAction bean, Integer actionId) {
        return this.userActionMapper.updateByActionId(bean, actionId);
    }

    /**
     * 根据ActionId删除
     */
    @Override
    public Integer deleteUserActionByActionId(Integer actionId) {
        return this.userActionMapper.deleteByActionId(actionId);
    }

    /**
     * 根据PostIdAndCommentIdAndActionTypeAndUserId获取对象
     */
    @Override
    public UserAction getUserActionByPostIdAndCommentIdAndActionTypeAndUserId(String postId, Integer commentId, Integer actionType, String userId) {
        return this.userActionMapper.selectByPostIdAndCommentIdAndActionTypeAndUserId(postId, commentId, actionType, userId);
    }

    /**
     * 根据PostIdAndCommentIdAndActionTypeAndUserId修改
     */
    @Override
    public Integer updateUserActionByPostIdAndCommentIdAndActionTypeAndUserId(UserAction bean, String postId, Integer commentId, Integer actionType, String userId) {
        return this.userActionMapper.updateByPostIdAndCommentIdAndActionTypeAndUserId(bean, postId, commentId, actionType, userId);
    }

    /**
     * 根据PostIdAndCommentIdAndActionTypeAndUserId删除
     */
    @Override
    public Integer deleteUserActionByPostIdAndCommentIdAndActionTypeAndUserId(String postId, Integer commentId, Integer actionType, String userId) {
        return this.userActionMapper.deleteByPostIdAndCommentIdAndActionTypeAndUserId(postId, commentId, actionType, userId);
    }
}