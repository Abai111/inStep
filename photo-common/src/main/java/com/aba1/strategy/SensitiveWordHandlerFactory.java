package com.aba1.strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 敏感词处理器工厂
 */
@Component
public class SensitiveWordHandlerFactory {

    private final Map<String, SensitiveWordHandler> handlerMap = new ConcurrentHashMap<>();

    @Autowired
    public SensitiveWordHandlerFactory(List<SensitiveWordHandler> handlers) {
        for (SensitiveWordHandler handler : handlers) {
            handlerMap.put(handler.getType(), handler);
        }
    }

    /**
     * 根据类型获取处理器
     *
     * @param type 内容类型
     * @return 对应的处理器
     */
    public SensitiveWordHandler getHandler(String type) {
        SensitiveWordHandler handler = handlerMap.get(type);
        if (handler == null) {
            throw new IllegalArgumentException("未找到对应的敏感词处理器: " + type);
        }
        return handler;
    }
}
