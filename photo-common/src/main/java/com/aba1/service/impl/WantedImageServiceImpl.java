package com.aba1.service.impl;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.po.WantedImage;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.WantedImageQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.mappers.WantedImageMapper;
import com.aba1.service.WantedImageService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 业务接口实现
 */
@Service("wantedImageService")
public class WantedImageServiceImpl implements WantedImageService {

    @Resource
    private WantedImageMapper<WantedImage, WantedImageQuery> wantedImageMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<WantedImage> findListByParam(WantedImageQuery param) {
        return this.wantedImageMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(WantedImageQuery param) {
        return this.wantedImageMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<WantedImage> findListByPage(WantedImageQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<WantedImage> list = this.findListByParam(param);
        PaginationResultVO<WantedImage> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(WantedImage bean) {
        return this.wantedImageMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<WantedImage> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.wantedImageMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<WantedImage> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.wantedImageMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(WantedImage bean, WantedImageQuery param) {
        StringTools.checkParam(param);
        return this.wantedImageMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(WantedImageQuery param) {
        StringTools.checkParam(param);
        return this.wantedImageMapper.deleteByParam(param);
    }

    /**
     * 根据ImageId获取对象
     */
    @Override
    public WantedImage getWantedImageByImageId(Integer imageId) {
        return this.wantedImageMapper.selectByImageId(imageId);
    }

    /**
     * 根据ImageId修改
     */
    @Override
    public Integer updateWantedImageByImageId(WantedImage bean, Integer imageId) {
        return this.wantedImageMapper.updateByImageId(bean, imageId);
    }

    /**
     * 根据ImageId删除
     */
    @Override
    public Integer deleteWantedImageByImageId(Integer imageId) {
        return this.wantedImageMapper.deleteByImageId(imageId);
    }

    /**
     * 根据WantedId查询图片列表
     */
    @Override
    public List<WantedImage> getWantedImageListByWantedId(Integer wantedId) {
        WantedImageQuery query = new WantedImageQuery();
        query.setWantedId(wantedId);
        return this.findListByParam(query);
    }
}