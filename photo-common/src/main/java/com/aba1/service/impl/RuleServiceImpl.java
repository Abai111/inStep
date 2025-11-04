package com.aba1.service.impl;

import com.aba1.entity.po.CommentInfo;
import com.aba1.entity.po.PostInfo;
import com.aba1.fucntion.QualityFactorFunction;
import com.aba1.fucntion.ValidLikeFunction;
import com.aba1.service.BaseConfigService;
import com.aba1.service.RuleService;
import com.alibaba.qlexpress4.Express4Runner;
import com.alibaba.qlexpress4.QLOptions;
import com.alibaba.qlexpress4.QLResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 规则服务实现类
 */
@Service("ruleService")
@Slf4j
public class RuleServiceImpl implements RuleService {

    static final String COMMENT_HEAT_EXPRESS = "评论热度计算公式";

    static final String TOPIC_HEAT_EXPRESS = "帖子热度计算公式";

    @Resource
    private Express4Runner expressRunner;

    @Resource
    private BaseConfigService baseConfigService;

    @PostConstruct
    public void init() throws Exception {
        // todo 敏感词还未完成
//        expressRunner.addFunction("敏感度", new SensitivityFunction());
        expressRunner.addFunction("质量因子", new QualityFactorFunction());
        expressRunner.addFunction("有效点赞量", new ValidLikeFunction());
        log.info("规则引擎初始化完成");
    }


    @Override
    public double getPostHeat(PostInfo postInfo) {
        Map<String, Object> context = new HashMap<>();
        // 帖子热度计算元素
        context.put("@总点赞量", postInfo.getLikeCount());
        // 获取帖子热度计算公式
        String express = baseConfigService.getBaseConfigByConfigKey(TOPIC_HEAT_EXPRESS).getConfigValue();
        // 执行表达式
        QLResult qLResult = expressRunner.execute(express, context, QLOptions.DEFAULT_OPTIONS);
        return (double) qLResult.getResult();
    }

    @Override
    public double getCommentHeat(CommentInfo commentInfo) {
        Map<String, Object> context = new HashMap<>();

        // 获取评论热度计算公式
        String express = baseConfigService.getBaseConfigByConfigKey(COMMENT_HEAT_EXPRESS).getConfigValue();
        // 执行表达式
        QLResult qLResult = expressRunner.execute(express, context, QLOptions.DEFAULT_OPTIONS);
        return (double) qLResult.getResult();
    }
}
