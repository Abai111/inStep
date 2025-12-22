package com.aba1.service.impl;

import cn.hutool.core.date.DateTime;
import com.aba1.annotation.UserActionStatistic;
import com.aba1.entity.enums.PageSize;
import com.aba1.entity.enums.ResponseCodeEnum;
import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserAction;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserActionQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.CommentInfoMapper;
import com.aba1.mappers.PostInfoMapper;
import com.aba1.mappers.UserActionMapper;
import com.aba1.service.UserActionService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 用户行为 点赞、评论 业务接口实现
 */
@Service("userActionService")
public class UserActionServiceImpl implements UserActionService {

    @Resource
    private UserActionMapper<UserAction, UserActionQuery> userActionMapper;

    @Resource
    private PostInfoMapper<PostInfo, PostInfoQuery> postInfoMapper;

    @Resource
    private CommentInfoMapper<CommentInfo, CommentInfoQuery> commentInfoMapper;

    @Resource
    private SystemNotificationHelper systemNotificationHelper;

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

    @Override
    @UserActionStatistic
    public void saveAction(UserAction bean) {
        // 校验帖子是否存在
        PostInfo postInfo = postInfoMapper.selectByPostId(Integer.valueOf(bean.getPostId()));
        if (postInfo == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        bean.setPostUserId(String.valueOf(postInfo.getUserId()));
        bean.setActionTime(new DateTime(new Date()));
        // 校验用户行为类型是否存在
        UserActionTypeEnum userActionTypeEnum = UserActionTypeEnum.getByType(bean.getActionType());
        if (userActionTypeEnum == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        // 查询数据库中的用户操作记录
        UserAction dbUserAction = this.getUserActionByPostIdAndCommentIdAndActionTypeAndUserId(bean.getPostId(), bean.getCommentId() == null ? 0 : bean.getCommentId(), bean.getActionType(), bean.getUserId());
        Integer changeCount;
        switch (userActionTypeEnum) {
            // 帖子点赞，收藏
            case POST_LIKE:
            case POST_COLLECT:
                if (dbUserAction != null) {
                    // 如果存在，则意味着取消收藏或点赞,删除记录即可
                    this.userActionMapper.deleteByActionId(dbUserAction.getActionId());
                } else {
                    // 如果不存在，则新增
                    this.userActionMapper.insert(bean);
                    // 发送点赞或收藏通知（只在新增时发送）
                    if (userActionTypeEnum == UserActionTypeEnum.POST_LIKE) {
                        systemNotificationHelper.sendPostLikeNotification(Integer.valueOf(bean.getUserId()), Integer.valueOf(bean.getPostId()));
                    } else if (userActionTypeEnum == UserActionTypeEnum.POST_COLLECT) {
                        systemNotificationHelper.sendPostCollectNotification(Integer.valueOf(bean.getUserId()), Integer.valueOf(bean.getPostId()));
                    }
                }
                // 更新帖子的点赞数或收藏数
                changeCount = dbUserAction == null ? 1 : -1;
                postInfoMapper.updateCountInfo(bean.getPostId(), userActionTypeEnum.getFieldName(), changeCount);
                //TODO 更新elasticsearch收藏数量
                break;
            // 评论点赞，讨厌
            case COMMENT_LIKE:
            case COMMENT_HATE:
                UserActionTypeEnum opposeTypeEnum = UserActionTypeEnum.COMMENT_LIKE == userActionTypeEnum ? UserActionTypeEnum.COMMENT_HATE : UserActionTypeEnum.COMMENT_LIKE;
                // 查询数据库中的相反操作记录
                UserAction opposeAction = userActionMapper.selectByPostIdAndCommentIdAndActionTypeAndUserId(bean.getPostId(), bean.getCommentId(),
                        opposeTypeEnum.getType(), bean.getUserId());
                // 如果存在相反操作，则删除相反操作记录
                if (opposeAction != null) {
                    userActionMapper.deleteByActionId(opposeAction.getActionId());
                }
                // 如果不存在，则新增记录
                if (dbUserAction != null) {
                    userActionMapper.deleteByActionId(dbUserAction.getActionId());
                } else {
                    userActionMapper.insert(bean);
                    // 发送评论点赞通知（只在新增点赞时发送，不在讨厌时发送）
                    if (userActionTypeEnum == UserActionTypeEnum.COMMENT_LIKE) {
                        // 获取评论信息
                        CommentInfo comment = commentInfoMapper.selectByCommentId(bean.getCommentId());
                        if (comment != null) {
                            systemNotificationHelper.sendCommentLikeNotification(
                                    Integer.valueOf(bean.getUserId()),
                                    comment.getUserId(),
                                    bean.getCommentId(),
                                    Integer.valueOf(bean.getPostId())
                            );
                        }
                    }
                }
                changeCount = dbUserAction == null ? 1 : -1;
                Integer opposeChangeCount = changeCount * -1;
                commentInfoMapper.updateCountInfo(bean.getCommentId(),
                        userActionTypeEnum.getFieldName(),
                        changeCount,
                        opposeAction == null ? null : opposeTypeEnum.getFieldName(),
                        opposeChangeCount);
                break;
        }

    }
}