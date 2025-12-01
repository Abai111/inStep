package com.aba1.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.query.PhotoInitQuery;
import com.aba1.entity.po.PhotoInit;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.query.SimplePage;
import com.aba1.mappers.PhotoInitMapper;
import com.aba1.service.PhotoInitService;
import com.aba1.utils.StringTools;


/**
 * 业务接口实现
 */
@Service("photoInitService")
public class PhotoInitServiceImpl implements PhotoInitService {

    @Resource
    private PhotoInitMapper<PhotoInit, PhotoInitQuery> photoInitMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<PhotoInit> findListByParam(PhotoInitQuery param) {
        return this.photoInitMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(PhotoInitQuery param) {
        return this.photoInitMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<PhotoInit> findListByPage(PhotoInitQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<PhotoInit> list = this.findListByParam(param);
        PaginationResultVO<PhotoInit> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(PhotoInit bean) {
        return this.photoInitMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<PhotoInit> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.photoInitMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<PhotoInit> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.photoInitMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(PhotoInit bean, PhotoInitQuery param) {
        StringTools.checkParam(param);
        return this.photoInitMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(PhotoInitQuery param) {
        StringTools.checkParam(param);
        return this.photoInitMapper.deleteByParam(param);
    }

    /**
     * 根据PhotoId获取对象
     */
    @Override
    public PhotoInit getPhotoInitByPhotoId(Integer photoId) {
        return this.photoInitMapper.selectByPhotoId(photoId);
    }

    /**
     * 根据PhotoId修改
     */
    @Override
    public Integer updatePhotoInitByPhotoId(PhotoInit bean, Integer photoId) {
        return this.photoInitMapper.updateByPhotoId(bean, photoId);
    }

    /**
     * 根据PhotoId删除
     */
    @Override
    public Integer deletePhotoInitByPhotoId(Integer photoId) {
        return this.photoInitMapper.deleteByPhotoId(photoId);
    }
}