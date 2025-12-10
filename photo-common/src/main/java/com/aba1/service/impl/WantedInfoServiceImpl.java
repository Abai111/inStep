package com.aba1.service.impl;

import com.aba1.annotation.SensitiveCheck;
import com.aba1.entity.enums.ContentTypeEnum;
import com.aba1.entity.enums.PageSize;
import com.aba1.entity.enums.WantedTypeEnum;
import com.aba1.entity.po.WantedImage;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.query.WantedImageQuery;
import com.aba1.entity.query.WantedInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.WantedInfoVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.WantedImageMapper;
import com.aba1.mappers.WantedInfoMapper;
import com.aba1.service.WantedInfoService;
import com.aba1.utils.CopyTools;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 需求招募表 业务接口实现
 */
@Service("wantedInfoService")
public class WantedInfoServiceImpl implements WantedInfoService {

    @Resource
    private WantedImageMapper<WantedImage, WantedImageQuery> wantedImageMapper;

    @Resource
    private WantedInfoMapper<WantedInfo, WantedInfoQuery> wantedInfoMapper;

    @Resource
    private com.aba1.component.EsSearchComponent esSearchComponent;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<WantedInfo> findListByParam(WantedInfoQuery param) {
        return this.wantedInfoMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(WantedInfoQuery param) {
        return this.wantedInfoMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<WantedInfoVO> findListByPage(WantedInfoQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<WantedInfo> list = this.findListByParam(param);
        // 转换为VO对象
        List<WantedInfoVO> wantedInfoVOList = CopyTools.copyList(list, WantedInfoVO.class);
        for (WantedInfoVO wantedInfo : wantedInfoVOList) {
            WantedImageQuery wantedImageQuery = new WantedImageQuery();
            wantedImageQuery.setWantedId(wantedInfo.getWantedId());
            List<WantedImage> wantedImageList = wantedImageMapper.selectList(wantedImageQuery);
            wantedInfo.setWantedImagesPath(wantedImageList);
        }
        PaginationResultVO<WantedInfoVO> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), wantedInfoVOList);
        return result;
    }

    /**
     * 新增
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.WANTED, fields = {"title", "content"})
    public Integer add(WantedInfo bean) {
        Integer result = this.wantedInfoMapper.insert(bean);
        if (result > 0) {
            esSearchComponent.syncWantedToEs(bean);
        }
        return result;
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<WantedInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.wantedInfoMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<WantedInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.wantedInfoMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(WantedInfo bean, WantedInfoQuery param) {
        StringTools.checkParam(param);
        return this.wantedInfoMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(WantedInfoQuery param) {
        StringTools.checkParam(param);
        return this.wantedInfoMapper.deleteByParam(param);
    }

    /**
     * 根据WantedId获取对象
     */
    @Override
    public WantedInfo getWantedInfoByWantedId(Integer wantedId) {
        return this.wantedInfoMapper.selectByWantedId(wantedId);
    }

    /**
     * 根据WantedId修改
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.WANTED, fields = {"title", "content"})
    public Integer updateWantedInfoByWantedId(WantedInfo bean, Integer wantedId) {
        Integer result = this.wantedInfoMapper.updateByWantedId(bean, wantedId);
        if (result > 0) {
            WantedInfo updatedWanted = this.wantedInfoMapper.selectByWantedId(wantedId);
            if (updatedWanted != null) {
                esSearchComponent.syncWantedToEs(updatedWanted);
            }
        }
        return result;
    }

    /**
     * 根据WantedId删除
     */
    @Override
    public Integer deleteWantedInfoByWantedId(Integer wantedId) {
        Integer result = this.wantedInfoMapper.deleteByWantedId(wantedId);
        if (result > 0) {
            esSearchComponent.deleteWantedFromEs(wantedId);
        }
        return result;
    }

    @Override
    public void addWantedImages(Integer newWantedId, List<String> imagePaths) {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return;
        }
        List<com.aba1.entity.po.WantedImage> wantedInfoImages = new ArrayList<>();
        for (String imagePath : imagePaths) {
            WantedImage wantedInfoImage = new WantedImage();
            wantedInfoImage.setWantedId(newWantedId);
            wantedInfoImage.setImagePath(imagePath);
            wantedInfoImages.add(wantedInfoImage);
        }
        this.wantedImageMapper.insertBatch(wantedInfoImages);
    }

    @Override
    public void check(WantedInfo wanted, MultipartFile[] files) {
        //当招募是金额类型时
        if (wanted.getWantedType().equals(WantedTypeEnum.MONEY.getValue())) {
            //接单金额校验
            if (wanted.getMoney() <= 0) {
                throw new BusinessException("请输入金额");
            }
            //接单图片校验
            if (files == null || files.length == 0) {
                throw new BusinessException("发布接单类型的招募时例图不能为空");
            }
        }
    }
}