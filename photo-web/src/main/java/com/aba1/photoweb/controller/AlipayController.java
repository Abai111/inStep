package com.aba1.photoweb.controller;

import com.aba1.service.AlipayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝回调控制器
 */
@RestController
@RequestMapping("/alipay")
public class AlipayController {

    private static final Logger logger = LoggerFactory.getLogger(AlipayController.class);

    @Resource
    private AlipayService alipayService;

    /**
     * 支付宝异步回调通知
     */
    @RequestMapping("/notify")
    public String notify(HttpServletRequest request) {
        logger.info("收到支付宝异步通知");

        // 获取支付宝POST过来的所有参数
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();

        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }

        // 处理回调
        return alipayService.handleNotify(params);
    }

    /**
     * 支付宝同步返回页面
     */
    @RequestMapping("/return")
    public String returnUrl(HttpServletRequest request) {
        logger.info("用户从支付宝返回");

        // 获取支付宝GET过来的所有参数
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();

        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }

        // 打印所有接收到的参数（调试用）
        logger.info("收到的支付宝返回参数：");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            logger.info("参数：{} = {}", entry.getKey(), entry.getValue());
        }

        try {
            // 验证签名
            boolean signVerified = alipayService.verifyNotify(params);
            logger.info("签名验证结果：{}", signVerified);

            if (signVerified) {
                String outTradeNo = params.get("out_trade_no");
                String tradeStatus = params.get("trade_status");
                logger.info("支付成功返回，订单号：{}，交易状态：{}", outTradeNo, tradeStatus);

                // 同步返回也处理订单状态更新（防止异步通知失败）
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    alipayService.handleNotify(params);
                }

                // 重定向到前端订单支付页面（使用replace避免回退到支付宝页面）
                return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>支付成功</title></head><body>" +
                        "<script>window.location.replace('http://localhost:3000/orderPay?orderId=" + outTradeNo + "&success=true');</script>" +
                        "<p>支付成功，正在跳转...</p></body></html>";
            } else {
                logger.error("支付返回签名验证失败，请检查支付宝公钥配置");
                logger.error("订单号：{}", params.get("out_trade_no"));
                logger.error("交易状态：{}", params.get("trade_status"));
                String outTradeNo = params.get("out_trade_no");
                return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>支付失败</title></head><body>" +
                        "<script>window.location.replace('http://localhost:3000/orderPay?orderId=" + outTradeNo + "&error=verify_failed');</script>" +
                        "<p>支付验证失败，正在返回...</p></body></html>";
            }
        } catch (Exception e) {
            logger.error("处理支付返回异常", e);
            String outTradeNo = params.get("out_trade_no");
            return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>支付异常</title></head><body>" +
                    "<script>window.location.replace('http://localhost:3000/orderPay?orderId=" + outTradeNo + "&error=exception');</script>" +
                    "<p>支付处理异常，正在返回...</p></body></html>";
        }
    }
}
