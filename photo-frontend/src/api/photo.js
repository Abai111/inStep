import request from '../utils/request'

/**
 * 上传底片（摄影师）
 */
export function uploadPhotoInit(formData) {
    return request({
        url: '/web/photoInit/uploadPhotoInit',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 获取订单的所有底片
 */
export function getPhotoInitsByOrderId(orderId) {
    return request({
        url: '/web/photoInit/getPhotoInitsByOrderId',
        method: 'get',
        params: {orderId}
    })
}

/**
 * 模特选择底片
 */
export function selectPhotoInits(orderId, photoIds) {
    return request({
        url: '/web/photoInit/selectPhotoInits',
        method: 'post',
        params: {orderId},
        data: photoIds
    })
}

/**
 * 上传成片（摄影师）
 */
export function uploadPhotoFinal(formData) {
    return request({
        url: '/web/photoFinal/uploadPhotoFinal',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 获取订单的所有成片
 */
export function getPhotoFinalsByOrderId(orderId) {
    return request({
        url: '/web/photoFinal/getPhotoFinalsByOrderId',
        method: 'get',
        params: {orderId}
    })
}
