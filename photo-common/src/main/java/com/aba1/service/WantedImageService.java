package com.aba1.service;

import com.aba1.entity.po.WantedImage;
import com.aba1.entity.query.WantedImageQuery;
import com.aba1.entity.vo.PaginationResultVO;

import java.util.List;


/**
 * 业务接口
 */
public interface WantedImageService {

    /**
     * 根据条件查询列表
     */
    List<WantedImage> findListByParam(WantedImageQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(WantedImageQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<WantedImage> findListByPage(WantedImageQuery param);

    /**
     * 新增
     */
    Integer add(WantedImage bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<WantedImage> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<WantedImage> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(WantedImage bean, WantedImageQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(WantedImageQuery param);

    /**
     * 根据ImageId查询对象
     */
    WantedImage getWantedImageByImageId(Integer imageId);


    /**
     * 根据ImageId修改
     */
    Integer updateWantedImageByImageId(WantedImage bean, Integer imageId);


    /**
     * 根据ImageId删除
     */
    Integer deleteWantedImageByImageId(Integer imageId);

    /**
     * 根据WantedId查询图片列表
     */
    List<WantedImage> getWantedImageListByWantedId(Integer wantedId);

}