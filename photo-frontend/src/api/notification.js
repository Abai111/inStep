import request from '../utils/request'

/**
 * 获取通知列表（分页）
 * @param {Object} params - { pageNo, pageSize, notificationType, readStatus }
 */
export function loadNotifications(params = {}) {
    return request({
        url: '/web/notification/loadNotifications',
        method: 'get',
        params
    })
}

/**
 * 获取未读通知数量
 */
export function getUnreadCount() {
    return request({
        url: '/web/notification/getUnreadCount',
        method: 'get'
    })
}

/**
 * 标记通知为已读
 * @param {Object} data - { messageId }
 */
export function markAsRead(data) {
    const body = new URLSearchParams()
    Object.entries(data).forEach(([key, value]) => {
        if (value !== undefined && value !== null) body.append(key, value)
    })
    return request({
        url: '/web/notification/markAsRead',
        method: 'post',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        data: body
    })
}

/**
 * 标记所有通知为已读
 */
export function markAllAsRead() {
    return request({
        url: '/web/notification/markAllAsRead',
        method: 'post'
    })
}

/**
 * 删除通知
 * @param {Object} data - { messageId }
 */
export function deleteNotification(data) {
    const body = new URLSearchParams()
    Object.entries(data).forEach(([key, value]) => {
        if (value !== undefined && value !== null) body.append(key, value)
    })
    return request({
        url: '/web/notification/deleteNotification',
        method: 'post',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        data: body
    })
}

/**
 * 清空已读通知
 */
export function clearReadNotifications() {
    return request({
        url: '/web/notification/clearReadNotifications',
        method: 'post'
    })
}

/**
 * 获取最近的未读通知（用于顶部通知栏）
 * @param {Object} params - { limit }
 */
export function getRecentUnread(params = {limit: 5}) {
    return request({
        url: '/web/notification/getRecentUnread',
        method: 'get',
        params
    })
}
