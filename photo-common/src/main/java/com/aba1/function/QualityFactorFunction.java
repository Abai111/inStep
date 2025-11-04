package com.aba1.function;

import com.alibaba.qlexpress4.runtime.Parameters;
import com.alibaba.qlexpress4.runtime.QContext;
import com.alibaba.qlexpress4.runtime.function.CustomFunction;
import org.springframework.stereotype.Component;

/**
 * 质量因子函数
 * 如果是长评论，返回1.2，如果是作者点赞，返回1.3，具备上述条件，返回1.5
 */
@Component
public class QualityFactorFunction implements CustomFunction {

    @Override
    public Object call(QContext qContext, Parameters parameters) throws Throwable {
        // 获取参数：多少字数属于长评论
        int longCommentThreshold = 50; // 默认50字为长评论
        if (parameters != null && parameters.size() > 0) {
            Object param = parameters.get(0);
            if (param instanceof Number) {
                longCommentThreshold = ((Number) param).intValue();
            }
        }

        // 从上下文中获取评论信息
        String content = (String) qContext.newScope().getSymbol("content").get();
        Boolean isAuthorLike = (Boolean) qContext.newScope().getSymbol("isAuthorLike").get();

        double qualityFactor = 1.0; // 默认质量因子

        // 判断是否为长评论
        boolean isLongComment = content != null && content.length() >= longCommentThreshold;

        // 判断是否具备所有条件
        if (isLongComment && Boolean.TRUE.equals(isAuthorLike)) {
            qualityFactor = 1.5;
        } else if (Boolean.TRUE.equals(isAuthorLike)) {
            qualityFactor = 1.3;
        } else if (isLongComment) {
            qualityFactor = 1.2;
        }

        return qualityFactor;
    }
}
