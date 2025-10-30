package com.aba1.service;

import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.WantedInfoQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.WantedInfoVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
 * 需求招募表 业务接口
 */
public interface WantedInfoService {

    /**
     * 根据条件查询列表
     */
    List<WantedInfo> findListByParam(WantedInfoQuery param);

    /**
     * 根据条件查询列表
     */
    Integer findCountByParam(WantedInfoQuery param);

    /**
     * 分页查询
     */
    PaginationResultVO<WantedInfoVO> findListByPage(WantedInfoQuery param);

    /**
     * 新增
     */
    Integer add(WantedInfo bean);

    /**
     * 批量新增
     */
    Integer addBatch(List<WantedInfo> listBean);

    /**
     * 批量新增/修改
     */
    Integer addOrUpdateBatch(List<WantedInfo> listBean);

    /**
     * 多条件更新
     */
    Integer updateByParam(WantedInfo bean, WantedInfoQuery param);

    /**
     * 多条件删除
     */
    Integer deleteByParam(WantedInfoQuery param);

    /**
     * 根据WantedId查询对象
     */
    WantedInfo getWantedInfoByWantedId(Integer wantedId);


    /**
     * 根据WantedId修改
     */
    Integer updateWantedInfoByWantedId(WantedInfo bean, Integer wantedId);


    /**
     * 根据WantedId删除
     */
    Integer deleteWantedInfoByWantedId(Integer wantedId);

    void addWantedImages(Integer newWantedId, List<String> imagePaths);

    void check(WantedInfo wanted, MultipartFile[] files);
}