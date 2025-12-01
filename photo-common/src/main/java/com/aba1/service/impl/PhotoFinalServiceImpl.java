package com.aba1.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.query.PhotoFinalQuery;
import com.aba1.entity.po.PhotoFinal;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.query.SimplePage;
import com.aba1.mappers.PhotoFinalMapper;
import com.aba1.service.PhotoFinalService;
import com.aba1.utils.StringTools;


/**
 * 业务接口实现
 */
@Service("photoFinalService")
public class PhotoFinalServiceImpl implements PhotoFinalService {

    @Resource
    private PhotoFinalMapper<PhotoFinal, PhotoFinalQuery> photoFinalMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<PhotoFinal> findListByParam(PhotoFinalQuery param) {
        return this.photoFinalMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(PhotoFinalQuery param) {
        return this.photoFinalMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<PhotoFinal> findListByPage(PhotoFinalQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<PhotoFinal> list = this.findListByParam(param);
        PaginationResultVO<PhotoFinal> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(PhotoFinal bean) {
        return this.photoFinalMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<PhotoFinal> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.photoFinalMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<PhotoFinal> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.photoFinalMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(PhotoFinal bean, PhotoFinalQuery param) {
        StringTools.checkParam(param);
        return this.photoFinalMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(PhotoFinalQuery param) {
        StringTools.checkParam(param);
        return this.photoFinalMapper.deleteByParam(param);
    }

    /**
     * 根据PhotoId获取对象
     */
    @Override
    public PhotoFinal getPhotoFinalByPhotoId(Integer photoId) {
        return this.photoFinalMapper.selectByPhotoId(photoId);
    }

    /**
     * 根据PhotoId修改
     */
    @Override
    public Integer updatePhotoFinalByPhotoId(PhotoFinal bean, Integer photoId) {
        return this.photoFinalMapper.updateByPhotoId(bean, photoId);
    }

    /**
     * 根据PhotoId删除
     */
    @Override
    public Integer deletePhotoFinalByPhotoId(Integer photoId) {
        return this.photoFinalMapper.deleteByPhotoId(photoId);
    }
}