package com.aba1.photoadmin.controller;

import com.aba1.controller.ABaseController;
import com.aba1.entity.po.BaseConfig;
import com.aba1.entity.query.BaseConfigQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.BaseConfigService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 基础配置表 Controller
 */
@RestController("baseConfigController")
@RequestMapping("/baseConfig")
public class BaseConfigController extends ABaseController {

    @Resource
    private BaseConfigService baseConfigService;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadDataList")
    public ResponseVO loadDataList(BaseConfigQuery query) {
        return getSuccessResponseVO(baseConfigService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(BaseConfig bean) {
        baseConfigService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增
     */
    @RequestMapping("/addBatch")
    public ResponseVO addBatch(@RequestBody List<BaseConfig> listBean) {
        baseConfigService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增/修改
     */
    @RequestMapping("/addOrUpdateBatch")
    public ResponseVO addOrUpdateBatch(@RequestBody List<BaseConfig> listBean) {
        baseConfigService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id查询对象
     */
    @RequestMapping("/getBaseConfigById")
    public ResponseVO getBaseConfigById(Long id) {
        return getSuccessResponseVO(baseConfigService.getBaseConfigById(id));
    }

    /**
     * 根据Id修改对象
     */
    @RequestMapping("/updateBaseConfigById")
    public ResponseVO updateBaseConfigById(BaseConfig bean, Long id) {
        baseConfigService.updateBaseConfigById(bean, id);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id删除
     */
    @RequestMapping("/deleteBaseConfigById")
    public ResponseVO deleteBaseConfigById(Long id) {
        baseConfigService.deleteBaseConfigById(id);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据ConfigKey查询对象
     */
    @RequestMapping("/getBaseConfigByConfigKey")
    public ResponseVO getBaseConfigByConfigKey(String configKey) {
        return getSuccessResponseVO(baseConfigService.getBaseConfigByConfigKey(configKey));
    }

    /**
     * 根据ConfigKey修改对象
     */
    @RequestMapping("/updateBaseConfigByConfigKey")
    public ResponseVO updateBaseConfigByConfigKey(BaseConfig bean, String configKey) {
        baseConfigService.updateBaseConfigByConfigKey(bean, configKey);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据ConfigKey删除
     */
    @RequestMapping("/deleteBaseConfigByConfigKey")
    public ResponseVO deleteBaseConfigByConfigKey(String configKey) {
        baseConfigService.deleteBaseConfigByConfigKey(configKey);
        return getSuccessResponseVO(null);
    }
}