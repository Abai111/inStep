package com.aba1.service;

import com.aba1.entity.po.PostImage;
import com.aba1.entity.query.PostImageQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 业务接口
 */
public interface PostImageService {

    /**
     * 根据条件查询列表
     */
    List<PostImage> findListByParam(PostImageQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(PostImageQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<PostImage> findListByPage(PostImageQuery param);

    /**
     * 新增
     */
    Integer add(PostImage bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<PostImage> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<PostImage> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(PostImage bean, PostImageQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(PostImageQuery param);

    /**
     * 根据ImageId查询对象
     */
    PostImage getPostImageByImageId(Integer imageId);


    /**
     * 根据ImageId修改
     */
    Integer updatePostImageByImageId(PostImage bean, Integer imageId);


    /**
     * 根据ImageId删除
     */
    Integer deletePostImageByImageId(Integer imageId);

    /**
     * 根据PostId删除
     */
    Integer deletePostImageByPostId(Integer postId);

    /**
     * 根据postId获取列表
     */
    List<PostImage> getPostImageListByPostId(Integer postId);

}