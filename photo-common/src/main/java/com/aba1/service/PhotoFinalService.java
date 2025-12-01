package com.aba1.service;

import java.util.List;

import com.aba1.entity.query.PhotoFinalQuery;
import com.aba1.entity.po.PhotoFinal;
import com.aba1.entity.vo.PaginationResultVO;


/**
 * 业务接口
 */
public interface PhotoFinalService {

    /**
     * 根据条件查询列表
     */
    List<PhotoFinal> findListByParam(PhotoFinalQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(PhotoFinalQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<PhotoFinal> findListByPage(PhotoFinalQuery param);

    /**
     * 新增
     */
    Integer add(PhotoFinal bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<PhotoFinal> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<PhotoFinal> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(PhotoFinal bean, PhotoFinalQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(PhotoFinalQuery param);

    /**
     * 根据PhotoId查询对象
     */
    PhotoFinal getPhotoFinalByPhotoId(Integer photoId);


    /**
     * 根据PhotoId修改
     */
    Integer updatePhotoFinalByPhotoId(PhotoFinal bean, Integer photoId);


    /**
     * 根据PhotoId删除
     */
    Integer deletePhotoFinalByPhotoId(Integer photoId);

}