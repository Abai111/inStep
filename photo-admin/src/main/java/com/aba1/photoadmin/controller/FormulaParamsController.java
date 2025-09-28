package com.aba1.photoadmin.controller;

import com.aba1.controller.ABaseController;
import com.aba1.entity.po.FormulaParams;
import com.aba1.entity.query.FormulaParamsQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.FormulaParamsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 公式参数表 Controller
 */
@RestController("formulaParamsController")
@RequestMapping("/formulaParams")
public class FormulaParamsController extends ABaseController {

    @Resource
    private FormulaParamsService formulaParamsService;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadDataList")
    public ResponseVO loadDataList(FormulaParamsQuery query) {
        return getSuccessResponseVO(formulaParamsService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(FormulaParams bean) {
        formulaParamsService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id查询对象
     */
    @RequestMapping("/getFormulaParamsById")
    public ResponseVO getFormulaParamsById(Long id) {
        return getSuccessResponseVO(formulaParamsService.getFormulaParamsById(id));
    }

    /**
     * 根据Id修改对象
     */
    @RequestMapping("/updateFormulaParamsById")
    public ResponseVO updateFormulaParamsById(FormulaParams bean, Long id) {
        formulaParamsService.updateFormulaParamsById(bean, id);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据Id删除
     */
    @RequestMapping("/deleteFormulaParamsById")
    public ResponseVO deleteFormulaParamsById(Long id) {
        formulaParamsService.deleteFormulaParamsById(id);
        return getSuccessResponseVO(null);
    }
}