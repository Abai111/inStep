package com.aba1.service.impl;

import com.aba1.entity.enums.BaseConfigEnum;
import com.aba1.entity.enums.CountTypeEnum;
import com.aba1.entity.enums.PageSize;
import com.aba1.entity.enums.ParamTypeEnum;
import com.aba1.entity.po.BaseConfig;
import com.aba1.entity.po.FormulaParams;
import com.aba1.entity.query.BaseConfigQuery;
import com.aba1.entity.query.FormulaParamsQuery;
import com.aba1.entity.query.SimplePage;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.exception.BusinessException;
import com.aba1.mappers.BaseConfigMapper;
import com.aba1.service.BaseConfigService;
import com.aba1.service.FormulaParamsService;
import com.aba1.utils.StringTools;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * 基础配置表 业务接口实现
 */
@Service("baseConfigService")
public class BaseConfigServiceImpl implements BaseConfigService {

    @Resource
    private BaseConfigMapper<BaseConfig, BaseConfigQuery> baseConfigMapper;
    @Resource
    private FormulaParamsService formulaParamService;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<BaseConfig> findListByParam(BaseConfigQuery param) {
        return this.baseConfigMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(BaseConfigQuery param) {
        return this.baseConfigMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<BaseConfig> findListByPage(BaseConfigQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<BaseConfig> list = this.findListByParam(param);
        PaginationResultVO<BaseConfig> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(BaseConfig bean) {
        check(bean);
        return this.baseConfigMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<BaseConfig> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.baseConfigMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<BaseConfig> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.baseConfigMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(BaseConfig bean, BaseConfigQuery param) {

        return this.baseConfigMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(BaseConfigQuery param) {
        StringTools.checkParam(param);
        return this.baseConfigMapper.deleteByParam(param);
    }

    /**
     * 根据Id获取对象
     */
    @Override
    public BaseConfig getBaseConfigById(Long id) {
        return this.baseConfigMapper.selectById(id);
    }

    /**
     * 根据Id修改
     */
    @Override
    public Integer updateBaseConfigById(BaseConfig bean, Long id) {
        return this.baseConfigMapper.updateById(bean, id);
    }

    /**
     * 根据Id删除
     */
    @Override
    public Integer deleteBaseConfigById(Long id) {
        return this.baseConfigMapper.deleteById(id);
    }

    /**
     * 根据ConfigKey获取对象
     */
    @Override
    public BaseConfig getBaseConfigByConfigKey(String configKey) {
        return this.baseConfigMapper.selectByConfigKey(configKey);
    }

    /**
     * 根据ConfigKey修改
     */
    @Override
    public Integer updateBaseConfigByConfigKey(BaseConfig bean, String configKey) {
        check(bean);
        return this.baseConfigMapper.updateByConfigKey(bean, configKey);
    }

    /**
     * 根据ConfigKey删除
     */
    @Override
    public Integer deleteBaseConfigByConfigKey(String configKey) {
        return this.baseConfigMapper.deleteByConfigKey(configKey);
    }

    /**
     * 校验基础配置公式合法性
     */
    public boolean check(BaseConfig param) {
        String baseConfigKey = param.getConfigKey();
        if (BaseConfigEnum.POST.getMsg().equals(baseConfigKey)) {
            validateFormulaParams(param.getConfigValue(), CountTypeEnum.POST.getCode());
        } else if (BaseConfigEnum.COMMENT.getMsg().equals(baseConfigKey)) {
            validateFormulaParams(param.getConfigValue(), CountTypeEnum.COMMENT.getCode());
        } else {
            return false;
        }
        return true;
    }

    private void validateFormulaParams(String formula, Integer countType) {
        if (formula == null || formula.trim().isEmpty()) {
            throw new BusinessException("公式不能为空");
        }

        //括号配对校验
        int paren = 0;
        for (char c : formula.toCharArray()) {
            if (c == '(') paren++;
            if (c == ')') paren--;
            if (paren < 0) throw new BusinessException("括号不匹配");
        }
        if (paren != 0) throw new BusinessException("括号不匹配");

        // 不能以运算符开头或结尾
        String trim = formula.trim();
        //找到第一个非空白字符
        char firstNonBlank = 0;
        for (int i = 0; i < trim.length(); i++) {
            char c = trim.charAt(i);
            if (!Character.isWhitespace(c)) {
                firstNonBlank = c;
                break;
            }
        }
        if (firstNonBlank == '+' || firstNonBlank == '-' || firstNonBlank == '*' || firstNonBlank == '/') {
            throw new BusinessException("公式不能以运算符开头");
        }
        //找到最后一个非空白字符
        char lastNonBlank = 0;
        for (int i = trim.length() - 1; i >= 0; i--) {
            char c = trim.charAt(i);
            if (!Character.isWhitespace(c)) {
                lastNonBlank = c;
                break;
            }
        }
        if (lastNonBlank == '+' || lastNonBlank == '-' || lastNonBlank == '*' || lastNonBlank == '/') {
            throw new BusinessException("公式不能以运算符结尾");
        }

        //括号后不能直接跟运算符
        if (Pattern.compile("\\(\\s*[+*/]").matcher(formula).find()) {
            throw new BusinessException("左括号后不能直接跟运算符（除了负号）");
        }

        //运算符后不能直接跟右括号
        if (Pattern.compile("[+\\-*/]\\s*\\)").matcher(formula).find()) {
            throw new BusinessException("运算符后不能直接跟右括号");
        }

        //连续运算符校验
        if (Pattern.compile("([+\\-*/]\\s+[+\\-*/])").matcher(formula).find()) {
            throw new BusinessException("公式中存在连续运算符");
        }

        //变量/函数之间不能直接相连，必须有运算符隔开
        if (Pattern.compile("(@[\\w\\u4e00-\\u9fa5]+)\\s*(@|#)").matcher(formula).find()) {
            throw new BusinessException("变量或函数之间必须有运算符隔开");
        }

        // 函数之间不能直接相连，必须有运算符隔开
        if (Pattern.compile("(\\)\\s*#)").matcher(formula).find()) {
            throw new BusinessException("函数之间必须有运算符隔开");
        }

        //变量后面不能直接跟数字，必须有运算符隔开
        if (Pattern.compile("(@[\\w\\u4e00-\\u9fa5]+)\\s*\\.?\\d+").matcher(formula).find()) {
            throw new BusinessException("变量后面不能直接跟数字，必须有运算符隔开");
        }

        //数字后面不能直接跟变量，必须有运算符隔开
        if (Pattern.compile("\\d+\\s*@").matcher(formula).find()) {
            throw new BusinessException("数字后面不能直接跟变量，必须有运算符隔开");
        }

        //函数后面不能直接跟数字，必须有运算符隔开
        if (Pattern.compile("(\\)\\s*\\d+)").matcher(formula).find()) {
            throw new BusinessException("函数后面不能直接跟数字，必须有运算符隔开");
        }

        //数字后面不能直接跟函数，必须有运算符隔开
        if (Pattern.compile("(\\d+\\s*#)").matcher(formula).find()) {
            throw new BusinessException("数字后面不能直接跟函数，必须有运算符隔开");
        }

        //非法数字格式（多个小数点）
        if (Pattern.compile("\\d+\\.\\d+\\.\\d+").matcher(formula).find()) {
            throw new BusinessException("数字格式不正确，不能包含多个小数点");
        }

        //数字不能以小数点结尾
        if (Pattern.compile("\\d+\\.(?!\\d)").matcher(formula).find()) {
            throw new BusinessException("数字不能以小数点结尾");
        }

        //检查是否有未带括号的函数名（先去除所有合法的#函数名(，再查找裸露的#函数名）
        String temp = formula.replaceAll("#[\\w\\u4e00-\\u9fa5]+\\s*\\(", "");
        Pattern nakedFuncPattern = Pattern.compile("#([\\w\\u4e00-\\u9fa5]+)");
        Matcher nakedFuncMatcher = nakedFuncPattern.matcher(temp);
        while (nakedFuncMatcher.find()) {
            throw new BusinessException("函数必须以括号结尾，不能单独出现：" + nakedFuncMatcher.group());
        }

        // 独立中文校验
        // 匹配不跟随@或#的中文字符
        String sanitized = formula
                .replaceAll("@[\\w\\u4e00-\\u9fa5]+", "")  // 移除变量
                .replaceAll("#[\\w\\u4e00-\\u9fa5]+\\s*\\([^)]*\\)", ""); // 移除函数
        if (Pattern.compile("[\\u4e00-\\u9fa5]").matcher(sanitized).find()) {
            throw new BusinessException("公式中的中文必须使用@变量或#函数()格式");
        }

        if (!formula.matches("[@#\\w\\u4e00-\\u9fa5+\\-*/().,，\\s]+")) {
            throw new BusinessException("公式中包含非法字符");
        }

        //校验变量和函数是否在参数列表中
        FormulaParamsQuery formulaParamsQuery = new FormulaParamsQuery();
        formulaParamsQuery.setCountType(countType);
        List<FormulaParams> params = formulaParamService.findListByParam(formulaParamsQuery);
        Set<String> validKeys = params.stream()
                .map(FormulaParams::getParamKey)
                .collect(Collectors.toSet());

        //创建函数名到参数个数的映射
        Map<String, Integer> functionParamCounts = params.stream()
                .filter(p -> ParamTypeEnum.FUNCTION.getCode().equals(p.getParamType()))
                .collect(Collectors.toMap(
                        FormulaParams::getParamKey,
                        FormulaParams::getParameterCount
                ));

        //校验变量
        Pattern varPattern = Pattern.compile("@([\\u4e00-\\u9fa5A-Za-z0-9_]+)");
        Matcher varMatcher = varPattern.matcher(formula);
        while (varMatcher.find()) {
            String key = "@" + varMatcher.group(1);
            if (!validKeys.contains(key)) {
                throw new BusinessException("无效参数: " + key);
            }
        }

        //校验函数
        Pattern funcPattern = Pattern.compile("#([\\u4e00-\\u9fa5A-Za-z0-9_]+)\\s*\\(([^)]*)\\)");
        Matcher funcMatcher = funcPattern.matcher(formula);
        while (funcMatcher.find()) {
            String funcName = funcMatcher.group(1);
            String funcArgs = funcMatcher.group(2);
            String key = "#" + funcName + "()";

            if (!validKeys.contains(key)) {
                throw new BusinessException("无效函数: " + funcMatcher.group());
            }

            //验证函数参数个数
            Integer expectedParamCount = functionParamCounts.get(key);
            if (expectedParamCount != null) {
                int actualParamCount = countFunctionParameters(funcArgs);
                if (actualParamCount != expectedParamCount) {
                    throw new BusinessException("函数 #" + funcName + " 期望 " + expectedParamCount + " 个参数，但实际提供了 " + actualParamCount + " 个参数");
                }
            }
        }
    }

    private int countFunctionParameters(String funcArgs) {
        if (funcArgs == null || funcArgs.trim().isEmpty()) {
            return 0;
        }

        String trimmedArgs = funcArgs.trim();
        if (trimmedArgs.isEmpty()) {
            return 0;
        }

        //分割参数，考虑嵌套括号的情况
        int paramCount = 0;
        int parenLevel = 0;
        int startPos = 0;

        for (int i = 0; i < trimmedArgs.length(); i++) {
            char c = trimmedArgs.charAt(i);

            if (c == '(') {
                parenLevel++;
            } else if (c == ')') {
                parenLevel--;
            } else if (c == ',' && parenLevel == 0) {
                //只有在括号层级为0时，逗号才表示参数分隔符
                paramCount++;
                startPos = i + 1;
            }
        }

        // 最后一个参数
        if (startPos < trimmedArgs.length()) {
            paramCount++;
        }

        return paramCount;
    }
}