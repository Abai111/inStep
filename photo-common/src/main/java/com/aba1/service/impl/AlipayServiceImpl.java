package com.aba1.service.impl;

import com.aba1.config.AlipayConfig;
import com.aba1.entity.po.OrderInfo;
import com.aba1.service.AlipayService;
import com.aba1.service.OrderInfoService;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 支付宝支付服务实现类
 */
@Service("alipayService")
public class AlipayServiceImpl implements AlipayService {

    private static final Logger logger = LoggerFactory.getLogger(AlipayServiceImpl.class);

    @Resource
    private AlipayConfig alipayConfig;

    @Resource
    private OrderInfoService orderInfoService;

    /**
     * 获取支付宝客户端
     */
    private AlipayClient getAlipayClient() {
        return new DefaultAlipayClient(
                alipayConfig.getGatewayUrl(),
                alipayConfig.getAppId(),
                alipayConfig.getMerchantPrivateKey(),
                "json",
                alipayConfig.getCharset(),
                alipayConfig.getAlipayPublicKey(),
                alipayConfig.getSignType()
        );
    }

    @Override
    public String createPayment(Long orderId, String subject, String totalAmount) throws AlipayApiException {
        AlipayClient alipayClient = getAlipayClient();

        // 创建API对应的request
        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();

        // 设置回调地址
        alipayRequest.setReturnUrl(alipayConfig.getReturnUrl());
        alipayRequest.setNotifyUrl(alipayConfig.getNotifyUrl());

        // 使用Model设置订单信息（推荐方式）
        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(String.valueOf(orderId));  // 商户订单号
        model.setProductCode("FAST_INSTANT_TRADE_PAY");  // 产品码
        model.setTotalAmount(totalAmount);  // 订单金额
        model.setSubject(subject);  // 订单标题
        model.setBody("订单ID:" + orderId);  // 订单描述

        alipayRequest.setBizModel(model);

        // 调用SDK生成表单
        String form = alipayClient.pageExecute(alipayRequest).getBody();

        logger.info("创建支付订单成功，订单ID：{}，金额：{}，标题：{}", orderId, totalAmount, subject);

        return form;
    }

    @Override
    public boolean verifyNotify(Map<String, String> params) throws AlipayApiException {
        // 调用SDK验证签名
        return AlipaySignature.rsaCheckV1(
                params,
                alipayConfig.getAlipayPublicKey(),
                alipayConfig.getCharset(),
                alipayConfig.getSignType()
        );
    }

    @Override
    public String handleNotify(Map<String, String> params) {
        try {
            // 验证签名
            boolean signVerified = verifyNotify(params);
            if (!signVerified) {
                logger.error("支付宝回调签名验证失败");
                return "failure";
            }

            // 获取回调参数
            String outTradeNo = params.get("out_trade_no"); // 商户订单号（订单ID）
            String tradeStatus = params.get("trade_status"); // 交易状态
            String tradeNo = params.get("trade_no"); // 支付宝交易号

            logger.info("支付宝回调：订单号={}, 交易状态={}, 支付宝交易号={}", outTradeNo, tradeStatus, tradeNo);

            // 查询订单
            Long orderId = Long.parseLong(outTradeNo);
            OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);

            if (orderInfo == null) {
                logger.error("订单不存在：{}", orderId);
                return "failure";
            }

            // 判断交易状态
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 支付成功，更新订单状态
                if (orderInfo.getOrderStatus() == 0) {
                    OrderInfo updateOrder = new OrderInfo();
                    updateOrder.setOrderStatus(1); // 1：待拍摄
                    orderInfoService.updateOrderInfoByOrderId(updateOrder, orderId);
                    logger.info("订单支付成功，订单ID：{}", orderId);
                }
                return "success";
            }

            logger.info("交易状态不是成功状态：{}", tradeStatus);
            return "failure";

        } catch (Exception e) {
            logger.error("处理支付宝回调异常", e);
            return "failure";
        }
    }
}
