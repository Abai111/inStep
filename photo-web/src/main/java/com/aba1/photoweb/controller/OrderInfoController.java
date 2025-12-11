package com.aba1.photoweb.controller;

import com.aba1.controller.ABaseController;
import com.aba1.entity.po.OrderInfo;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.OrderInfoQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.service.AlipayService;
import com.aba1.service.OrderInfoService;
import com.aba1.service.WantedInfoService;
import com.alipay.api.AlipayApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 订单表 Controller
 */
@RestController("orderInfoController")
@RequestMapping("/orderInfo")
public class OrderInfoController extends ABaseController {

    private static final Logger logger = LoggerFactory.getLogger(OrderInfoController.class);

    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private WantedInfoService wantedInfoService;

    @Resource
    private AlipayService alipayService;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadDataList")
    public ResponseVO loadDataList(OrderInfoQuery query) {
        return getSuccessResponseVO(orderInfoService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(OrderInfo bean) {
        orderInfoService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增
     */
    @RequestMapping("/addBatch")
    public ResponseVO addBatch(@RequestBody List<OrderInfo> listBean) {
        orderInfoService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增/修改
     */
    @RequestMapping("/addOrUpdateBatch")
    public ResponseVO addOrUpdateBatch(@RequestBody List<OrderInfo> listBean) {
        orderInfoService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据OrderId查询对象
     */
    @RequestMapping("/getOrderInfoByOrderId")
    public ResponseVO getOrderInfoByOrderId(Long orderId) {
        return getSuccessResponseVO(orderInfoService.getOrderInfoByOrderId(orderId));
    }

    /**
     * 根据OrderId修改对象
     */
    @RequestMapping("/updateOrderInfoByOrderId")
    public ResponseVO updateOrderInfoByOrderId(OrderInfo bean, Long orderId) {
        orderInfoService.updateOrderInfoByOrderId(bean, orderId);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据OrderId删除
     */
    @RequestMapping("/deleteOrderInfoByOrderId")
    public ResponseVO deleteOrderInfoByOrderId(Long orderId) {
        orderInfoService.deleteOrderInfoByOrderId(orderId);
        return getSuccessResponseVO(null);
    }

    /**
     * 模拟付款（将订单状态从0待付款更新为1待拍摄）
     */
    @RequestMapping("/payOrder")
    public ResponseVO payOrder(Long orderId) {
        OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);
        if (orderInfo == null) {
            return getServerErrorResponseVO("订单不存在");
        }
        if (orderInfo.getOrderStatus() != 0) {
            return getServerErrorResponseVO("订单状态不正确，无法支付");
        }

        // 更新订单状态为待拍摄
        OrderInfo updateOrder = new OrderInfo();
        updateOrder.setOrderStatus(1);  // 1：待拍摄
        orderInfoService.updateOrderInfoByOrderId(updateOrder, orderId);

        return getSuccessResponseVO(null);
    }

    /**
     * 查询用户的订单列表（根据用户角色）
     */
    @RequestMapping("/getMyOrders")
    public ResponseVO getMyOrders(Integer userId) {
        if (userId == null) {
            return getServerErrorResponseVO("用户ID不能为空");
        }

        OrderInfoQuery query = new OrderInfoQuery();
        // 查询用户作为发布者或接受者的所有订单
        List<OrderInfo> postOrders = orderInfoService.findListByParam(new OrderInfoQuery() {{
            setPostId(userId);
        }});
        List<OrderInfo> receiverOrders = orderInfoService.findListByParam(new OrderInfoQuery() {{
            setReceiverId(userId);
        }});

        // 合并两个列表
        postOrders.addAll(receiverOrders);

        // 关联查询招募信息，填充价格和标题
        for (OrderInfo order : postOrders) {
            if (order.getWantedId() != null) {
                WantedInfo wantedInfo = wantedInfoService.getWantedInfoByWantedId(order.getWantedId());
                if (wantedInfo != null) {
                    order.setMoney(wantedInfo.getMoney());
                    order.setWantedTitle(wantedInfo.getTitle());
                }
            }
        }

        return getSuccessResponseVO(postOrders);
    }

    /**
     * 完成订单（将订单状态更新为已完成）
     */
    @RequestMapping("/completeOrder")
    public ResponseVO completeOrder(Long orderId) {
        OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);
        if (orderInfo == null) {
            return getServerErrorResponseVO("订单不存在");
        }
        if (orderInfo.getOrderStatus() != 1 && orderInfo.getOrderStatus() != 2) {
            return getServerErrorResponseVO("订单状态不正确，无法完成");
        }

        // 更新订单状态为已完成
        OrderInfo updateOrder = new OrderInfo();
        updateOrder.setOrderStatus(3);  // 3：已完成
        orderInfoService.updateOrderInfoByOrderId(updateOrder, orderId);

        return getSuccessResponseVO(null);
    }

    /**
     * 创建支付宝支付订单
     */
    @RequestMapping("/createAlipayOrder")
    public ResponseVO createAlipayOrder(Long orderId) {
        try {
            // 查询订单信息
            OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);
            if (orderInfo == null) {
                return getServerErrorResponseVO("订单不存在");
            }

            // 检查订单状态
            if (orderInfo.getOrderStatus() != 0) {
                return getServerErrorResponseVO("订单状态不正确，无法支付");
            }

            // 查询招募信息，获取金额和标题
            WantedInfo wantedInfo = wantedInfoService.getWantedInfoByWantedId(orderInfo.getWantedId());
            if (wantedInfo == null) {
                return getServerErrorResponseVO("招募信息不存在");
            }

            // 检查金额
            if (wantedInfo.getMoney() == null || wantedInfo.getMoney() < 0) {
                return getServerErrorResponseVO("订单金额无效");
            }

            // 特殊处理：0元订单直接标记为已支付
            if (wantedInfo.getMoney() == 0) {
                OrderInfo updateOrder = new OrderInfo();
                updateOrder.setOrderStatus(1); // 1：待拍摄
                orderInfoService.updateOrderInfoByOrderId(updateOrder, orderId);

                logger.info("0元订单自动完成支付，订单ID：{}", orderId);

                // 返回特殊标记，告诉前端是0元订单
                return getSuccessResponseVO("FREE_ORDER");
            }

            // 调用支付宝服务创建支付订单
            String subject = wantedInfo.getTitle();
            // 格式化金额为两位小数（支付宝要求）
            String totalAmount = String.format("%.2f", wantedInfo.getMoney());

            String payForm = alipayService.createPayment(orderId, subject, totalAmount);

            logger.info("创建支付宝订单成功，订单ID：{}", orderId);

            return getSuccessResponseVO(payForm);

        } catch (AlipayApiException e) {
            logger.error("创建支付宝订单失败", e);
            return getServerErrorResponseVO("创建支付订单失败：" + e.getMessage());
        } catch (Exception e) {
            logger.error("创建支付宝订单异常", e);
            return getServerErrorResponseVO("创建支付订单异常");
        }
    }
}