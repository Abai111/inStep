package com.aba1.service.impl;

import cn.hutool.core.date.DateTime;
import com.aba1.annotation.SensitiveCheck;
import com.aba1.entity.enums.ContentTypeEnum;
import com.aba1.entity.enums.PageSize;
import com.aba1.entity.enums.ResponseCodeEnum;
import com.aba1.entity.enums.UserActionTypeEnum;
import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.entity.po.UserInfo;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.UserInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.CommentInfoMapper;
import com.aba1.mappers.PostInfoMapper;
import com.aba1.mappers.UserInfoMapper;
import com.aba1.service.CommentInfoService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 评论表 业务接口实现
 */
@Service("commentInfoService")
public class CommentInfoServiceImpl implements CommentInfoService {

    @Resource
    private CommentInfoMapper<CommentInfo, CommentInfoQuery> commentInfoMapper;

    @Resource
    private PostInfoMapper<PostInfo, PostInfoQuery> postInfoMapper;

    @Resource
    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

    @Resource
    private SystemNotificationHelper systemNotificationHelper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<CommentInfo> findListByParam(CommentInfoQuery param) {
        if (param.getLoadChildComment() != null && param.getLoadChildComment()) {
            return this.commentInfoMapper.selectListWithChildren(param);
        }
        return this.commentInfoMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(CommentInfoQuery param) {
        return this.commentInfoMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<CommentInfo> findListByPage(CommentInfoQuery param) {
        // 如果需要加载子评论，则只查询父评论进行分页
        boolean loadChildComment = param.getLoadChildComment() != null && param.getLoadChildComment();

        if (loadChildComment) {
            // 创建父评论查询条件
            CommentInfoQuery parentQuery = new CommentInfoQuery();
            parentQuery.setPostId(param.getPostId());
            parentQuery.setParentId(0); // 只查询父评论
            parentQuery.setOrderBy(param.getOrderBy());

            // 只查询父评论进行分页
            int count = this.findCountByParam(parentQuery);
            int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

            SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
            parentQuery.setSimplePage(page);

            // 查询父评论列表
            List<CommentInfo> parentList = this.commentInfoMapper.selectList(parentQuery);

            // 为每个父评论加载子评论
            if (parentList != null && !parentList.isEmpty()) {
                for (CommentInfo parentComment : parentList) {
                    // 获取子评论总数
                    Integer childCommentCount = this.commentInfoMapper.selectChildCommentCount(parentComment.getCommentId());
                    parentComment.setChildCommentCount(childCommentCount);

                    // 设置首次加载数量（默认为2条）
                    Integer firstLoadCount = param.getChildCommentFirstLoadCount() != null ? param.getChildCommentFirstLoadCount() : 2;

                    // 查询前N条子评论
                    List<CommentInfo> children = this.commentInfoMapper.selectChildCommentByPage(
                            parentComment.getCommentId(), 0, firstLoadCount);
                    parentComment.setChildren(children);

                    // 设置子评论分页信息
                    parentComment.setChildCommentFirstLoadCount(firstLoadCount);
                    parentComment.setChildCommentLoadCount(param.getChildCommentLoadCount() != null ? param.getChildCommentLoadCount() : 8);
                    parentComment.setChildCommentPageNo(1); // 首次加载为第1页
                }
            }

            PaginationResultVO<CommentInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), parentList);
            return result;
        } else {
            // 不需要加载子评论，使用原来的逻辑
            int count = this.findCountByParam(param);
            int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

            SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
            param.setSimplePage(page);
            List<CommentInfo> list = this.findListByParam(param);
            PaginationResultVO<CommentInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
            return result;
        }
    }

    /**
     * 新增
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.COMMENT, fields = {"content"})
    public Integer add(CommentInfo bean) {
        return this.commentInfoMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<CommentInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.commentInfoMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<CommentInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.commentInfoMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(CommentInfo bean, CommentInfoQuery param) {
        StringTools.checkParam(param);
        return this.commentInfoMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(CommentInfoQuery param) {
        StringTools.checkParam(param);
        return this.commentInfoMapper.deleteByParam(param);
    }

    /**
     * 根据CommentId获取对象
     */
    @Override
    public CommentInfo getCommentInfoByCommentId(Integer commentId) {
        return this.commentInfoMapper.selectByCommentId(commentId);
    }

    /**
     * 根据CommentId修改
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.COMMENT, fields = {"content"})
    public Integer updateCommentInfoByCommentId(CommentInfo bean, Integer commentId) {
        return this.commentInfoMapper.updateByCommentId(bean, commentId);
    }

    /**
     * 根据CommentId删除
     */
    @Override
    public Integer deleteCommentInfoByCommentId(Integer commentId) {
        return this.commentInfoMapper.deleteByCommentId(commentId);
    }

    @Override
    @SensitiveCheck(value = ContentTypeEnum.COMMENT, fields = {"content"})
    public void postComment(CommentInfo comment, Integer replyCommentId) {
        PostInfo postInfo = postInfoMapper.selectByPostId(comment.getPostId());
        if (postInfo == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        //是否为回复
        if (replyCommentId != null) {
            CommentInfo replyComment = getCommentInfoByCommentId(replyCommentId);
            if (replyComment == null || !replyComment.getPostId().equals(comment.getPostId())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600);
            }
            //判断是否为一级评论
            //如果回复的评论的父级id为0，该评论的父级id为回复的评论的id
            //如果回复的评论的父级id不为0，该评论的父级id为回复的评论的父级id
            if (replyComment.getParentId() == 0) {
                comment.setParentId(replyComment.getCommentId());
            } else {
                comment.setParentId(replyComment.getParentId());
                comment.setReplyUserId(replyComment.getUserId());
            }
            UserInfo userInfo = userInfoMapper.selectByUserId(replyComment.getUserId());
            comment.setReplyNickName(userInfo.getNickName());
            comment.setReplyAvatar(userInfo.getAvatar());
        } else {
            comment.setParentId(0);
        }
        comment.setPostTime(new DateTime(new Date()));
        comment.setPostUserId(postInfo.getUserId());
        this.commentInfoMapper.insert(comment);
        //增加评论数
        this.postInfoMapper.updateCountInfo(String.valueOf(postInfo.getPostId()), UserActionTypeEnum.POST_COMMENT.getFieldName(), 1);

        // 发送通知
        if (replyCommentId != null) {
            // 回复评论，发送回复通知
            Integer replyToUserId = comment.getReplyUserId() != null ? comment.getReplyUserId() : comment.getParentId();
            if (replyToUserId != null) {
                CommentInfo replyToComment = getCommentInfoByCommentId(replyCommentId);
                if (replyToComment != null && replyToComment.getUserId() != null) {
                    systemNotificationHelper.sendReplyNotification(
                            comment.getUserId(),
                            replyToComment.getUserId(),
                            comment.getCommentId(),
                            comment.getPostId(),
                            comment.getContent()
                    );
                }
            }
        } else {
            // 直接评论动态，发送评论通知
            systemNotificationHelper.sendPostCommentNotification(
                    comment.getUserId(),
                    comment.getPostId(),
                    comment.getCommentId(),
                    comment.getContent()
            );
        }
    }

    @Override
    public void deleteComment(Integer commentId, String userId) {
        //判断评论是否存在
        CommentInfo commentInfo = getCommentInfoByCommentId(commentId);
        if (commentInfo == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        //判断帖子是否存在
        PostInfo postInfo = postInfoMapper.selectByPostId(commentInfo.getPostId());
        if (postInfo == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        //判断是否为帖子作者
        if (!postInfo.getUserId().equals(Integer.valueOf(userId))) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        //判断是否为评论作者
        if (!commentInfo.getUserId().equals(Integer.valueOf(userId))) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        this.commentInfoMapper.deleteByCommentId(commentId);
        //删除评论数
        this.postInfoMapper.updateCountInfo(String.valueOf(postInfo.getPostId()), UserActionTypeEnum.POST_COMMENT.getFieldName(), -1);
        //如果删除的是父级评论，需要删除所有子评论
        if (commentInfo.getParentId() == 0) {
            //删除所有子评论
            CommentInfoQuery commentInfoQuery = new CommentInfoQuery();
            Integer commentCount = this.commentInfoMapper.selectCount(commentInfoQuery);
            commentInfoQuery.setParentId(commentId);
            this.commentInfoMapper.deleteByParam(commentInfoQuery);
            //删除所有子评论数
            this.postInfoMapper.updateCountInfo(String.valueOf(postInfo.getPostId()), UserActionTypeEnum.POST_COMMENT.getFieldName(), -commentCount);
        }
    }

    @Override
    public List<CommentInfo> loadMoreChildComments(Integer commentId, Integer pageNo, Integer loadCount) {
        // 验证参数
        if (commentId == null || commentId <= 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }

        if (pageNo == null || pageNo <= 0) {
            pageNo = 1;
        }

        if (loadCount == null || loadCount <= 0) {
            loadCount = 8; // 默认每次加载8条
        }

        // 计算起始位置
        int start;
        if (pageNo == 1) {
            start = 2;  // 第一页跳过前两条
        } else {
            start = (pageNo - 1) * loadCount + 2;  // 后续页继续跳过
        }

        // 查询子评论
        List<CommentInfo> childComments = this.commentInfoMapper.selectChildCommentByPage(commentId, start, loadCount);

        return childComments;
    }
}