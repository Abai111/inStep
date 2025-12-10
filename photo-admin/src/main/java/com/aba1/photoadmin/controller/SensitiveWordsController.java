package com.aba1.photoadmin.controller;

import com.aba1.controller.ABaseController;
import com.aba1.entity.po.SensitiveWords;
import com.aba1.entity.query.SensitiveWordsQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.SensitiveWordsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 敏感词表 Controller
 */
@RestController("sensitiveWordsController")
@RequestMapping("/sensitiveWords")
public class SensitiveWordsController extends ABaseController {

    @Resource
    private SensitiveWordsService sensitiveWordsService;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadDataList")
    public ResponseVO loadDataList(SensitiveWordsQuery query) {
        return getSuccessResponseVO(sensitiveWordsService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(SensitiveWords bean) {
        sensitiveWordsService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id查询对象
     */
    @RequestMapping("/getSensitiveWordsById")
    public ResponseVO getSensitiveWordsById(Long id) {
        return getSuccessResponseVO(sensitiveWordsService.getSensitiveWordsById(id));
    }

    /**
     * 根据Id修改对象
     */
    @RequestMapping("/updateSensitiveWordsById")
    public ResponseVO updateSensitiveWordsById(SensitiveWords bean, Long id) {
        sensitiveWordsService.updateSensitiveWordsById(bean, id);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id删除
     */
    @RequestMapping("/deleteSensitiveWordsById")
    public ResponseVO deleteSensitiveWordsById(Long id) {
        sensitiveWordsService.deleteSensitiveWordsById(id);
        return getSuccessResponseVO(null);
    }
}