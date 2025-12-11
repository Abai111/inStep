package com.aba1.service;

import com.alipay.api.AlipayApiException;

/**
 * 支付宝支付服务接口
 */
public interface AlipayService {

    /**
     * 创建支付订单（PC网站支付）
     *
     * @param orderId     订单ID
     * @param subject     订单标题
     * @param totalAmount 订单金额
     * @return 支付表单HTML
     */
    String createPayment(Long orderId, String subject, String totalAmount) throws AlipayApiException;

    /**
     * 验证支付宝回调签名
     *
     * @param params 回调参数
     * @return 是否验证成功
     */
    boolean verifyNotify(java.util.Map<String, String> params) throws AlipayApiException;

    /**
     * 处理支付回调
     *
     * @param params 回调参数
     * @return 处理结果
     */
    String handleNotify(java.util.Map<String, String> params);
}
