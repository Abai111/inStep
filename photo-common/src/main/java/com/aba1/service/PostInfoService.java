package com.aba1.service;

import com.aba1.entity.po.PostInfo;
import com.aba1.entity.query.PostInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.PostInfoVO;

import java.util.List;


/**
 * 帖子表 业务接口
 */
public interface PostInfoService {

    /**
     * 根据条件查询列表
     */
    List<PostInfo> findListByParam(PostInfoQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(PostInfoQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<PostInfoVO> findListByPage(PostInfoQuery param);

    /**
     * 新增
     */
    Integer add(PostInfo bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<PostInfo> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<PostInfo> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(PostInfo bean, PostInfoQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(PostInfoQuery param);

    /**
     * 根据PostId查询对象
     */
    PostInfo getPostInfoByPostId(Integer postId);


    /**
     * 根据PostId修改
     */
    Integer updatePostInfoByPostId(PostInfo bean, Integer postId);


    /**
     * 根据PostId删除
     */
    Integer deletePostInfoByPostId(Integer postId);

    void addPostImages(Integer newPostId, List<String> imagePaths);

    PostInfo findOneByPostInfoId(Integer postId);

    PaginationResultVO<PostInfoVO> findFollowPostList(Integer userId, PostInfoQuery query);

    PaginationResultVO<PostInfoVO> findUserCollection(String userId, Integer pageNo, Integer pageSize);
}