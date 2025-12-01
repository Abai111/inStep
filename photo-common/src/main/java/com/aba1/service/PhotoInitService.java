package com.aba1.service;

import java.util.List;

import com.aba1.entity.query.PhotoInitQuery;
import com.aba1.entity.po.PhotoInit;
import com.aba1.entity.vo.PaginationResultVO;


/**
 * 业务接口
 */
public interface PhotoInitService {

    /**
     * 根据条件查询列表
     */
    List<PhotoInit> findListByParam(PhotoInitQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(PhotoInitQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<PhotoInit> findListByPage(PhotoInitQuery param);

    /**
     * 新增
     */
    Integer add(PhotoInit bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<PhotoInit> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<PhotoInit> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(PhotoInit bean, PhotoInitQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(PhotoInitQuery param);

    /**
     * 根据PhotoId查询对象
     */
    PhotoInit getPhotoInitByPhotoId(Integer photoId);


    /**
     * 根据PhotoId修改
     */
    Integer updatePhotoInitByPhotoId(PhotoInit bean, Integer photoId);


    /**
     * 根据PhotoId删除
     */
    Integer deletePhotoInitByPhotoId(Integer photoId);

}