package com.aba1.service;

import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.query.CommentInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 评论表 业务接口
 */
public interface CommentInfoService {

    /**
     * 根据条件查询列表
     */
    List<CommentInfo> findListByParam(CommentInfoQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(CommentInfoQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<CommentInfo> findListByPage(CommentInfoQuery param);

    /**
     * 新增
     */
    Integer add(CommentInfo bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<CommentInfo> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<CommentInfo> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(CommentInfo bean, CommentInfoQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(CommentInfoQuery param);

    /**
     * 根据CommentId查询对象
     */
    CommentInfo getCommentInfoByCommentId(Integer commentId);


    /**
     * 根据CommentId修改
     */
    Integer updateCommentInfoByCommentId(CommentInfo bean, Integer commentId);


    /**
     * 根据CommentId删除
     */
    Integer deleteCommentInfoByCommentId(Integer commentId);

    void postComment(CommentInfo commentInfo, Integer replyCommentId);

    void deleteComment(Integer commentId, String userId);

    /**
     * 加载更多子评论
     *
     * @param commentId 父评论ID
     * @param pageNo    当前页码
     * @param loadCount 加载数量
     * @return 子评论列表
     */
    List<CommentInfo> loadMoreChildComments(Integer commentId, Integer pageNo, Integer loadCount);

}