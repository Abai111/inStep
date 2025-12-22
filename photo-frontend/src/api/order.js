import request from '../utils/request'

/**
 * 模拟支付订单
 */
export function payOrder(orderId) {
    return request({
        url: '/web/orderInfo/payOrder',
        method: 'post',
        params: {orderId}
    })
}

/**
 * 获取订单详情
 */
export function getOrderDetail(orderId) {
    return request({
        url: '/web/orderInfo/getOrderInfoByOrderId',
        method: 'get',
        params: {orderId}
    })
}

/**
 * 获取我的订单列表
 */
export function getMyOrders(userId) {
    return request({
        url: '/web/orderInfo/getMyOrders',
        method: 'get',
        params: {userId}
    })
}

/**
 * 获取待办订单列表（待付款、待拍摄）
 */
export function getPendingOrders() {
    return request({
        url: '/web/orderInfo/getPendingOrders',
        method: 'get'
    })
}

/**
 * 完成订单
 */
export function completeOrder(orderId) {
    return request({
        url: '/web/orderInfo/completeOrder',
        method: 'post',
        params: {orderId}
    })
}

/**
 * 创建支付宝支付订单
 */
export function createAlipayOrder(orderId) {
    return request({
        url: '/web/orderInfo/createAlipayOrder',
        method: 'post',
        params: {orderId}
    })
}
