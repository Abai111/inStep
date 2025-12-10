package com.aba1.photoadmin.controller;

import com.aba1.entity.po.InterceptionRecords;
import com.aba1.entity.query.InterceptionRecordsQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.InterceptionRecordsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 拦截记录表 Controller
 */
@RestController("interceptionRecordsController")
@RequestMapping("/interceptionRecords")
public class InterceptionRecordsController extends ABaseController {

    @Resource
    private InterceptionRecordsService interceptionRecordsService;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadDataList")
    public ResponseVO loadDataList(InterceptionRecordsQuery query) {
        return getSuccessResponseVO(interceptionRecordsService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(InterceptionRecords bean) {
        interceptionRecordsService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id查询对象
     */
    @RequestMapping("/getInterceptionRecordsById")
    public ResponseVO getInterceptionRecordsById(Long id) {
        return getSuccessResponseVO(interceptionRecordsService.getInterceptionRecordsById(id));
    }

    /**
     * 根据Id修改对象
     */
    @RequestMapping("/updateInterceptionRecordsById")
    public ResponseVO updateInterceptionRecordsById(InterceptionRecords bean, Long id) {
        interceptionRecordsService.updateInterceptionRecordsById(bean, id);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id删除
     */
    @RequestMapping("/deleteInterceptionRecordsById")
    public ResponseVO deleteInterceptionRecordsById(Long id) {
        interceptionRecordsService.deleteInterceptionRecordsById(id);
        return getSuccessResponseVO(null);
    }
}