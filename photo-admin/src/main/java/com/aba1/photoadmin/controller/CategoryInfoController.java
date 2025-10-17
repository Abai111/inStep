package com.aba1.photoadmin.controller;

import com.aba1.controller.ABaseController;
import com.aba1.entity.po.CategoryInfo;
import com.aba1.entity.query.CategoryInfoQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.CategoryInfoService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 分类表 Controller
 */
@RestController("categoryInfoController")
@RequestMapping("/categoryInfo")
public class CategoryInfoController extends ABaseController {

    @Resource
    private CategoryInfoService categoryInfoService;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadCategoryInfoList")
    public ResponseVO loadCategoryInfoList(CategoryInfoQuery query) {
        return getSuccessResponseVO(categoryInfoService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(CategoryInfo bean) {
        categoryInfoService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增
     */
    @RequestMapping("/addBatch")
    public ResponseVO addBatch(@RequestBody List<CategoryInfo> listBean) {
        categoryInfoService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增/修改
     */
    @RequestMapping("/addOrUpdateBatch")
    public ResponseVO addOrUpdateBatch(@RequestBody List<CategoryInfo> listBean) {
        categoryInfoService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据CategoryId查询对象
     */
    @RequestMapping("/getCategoryInfoByCategoryId")
    public ResponseVO getCategoryInfoByCategoryId(Integer categoryId) {
        return getSuccessResponseVO(categoryInfoService.getCategoryInfoByCategoryId(categoryId));
    }

    /**
     * 根据CategoryId修改对象
     */
    @RequestMapping("/updateCategoryInfoByCategoryId")
    public ResponseVO updateCategoryInfoByCategoryId(CategoryInfo bean, Integer categoryId) {
        categoryInfoService.updateCategoryInfoByCategoryId(bean, categoryId);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据CategoryId删除
     */
    @RequestMapping("/deleteCategoryInfoByCategoryId")
    public ResponseVO deleteCategoryInfoByCategoryId(Integer categoryId) {
        categoryInfoService.deleteCategoryInfoByCategoryId(categoryId);
        return getSuccessResponseVO(null);
    }
}