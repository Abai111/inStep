import request from '../utils/request'

export function getUserInfo(userId) {
    return request({
        url: '/web/UserCenter/getUserInfo',
        method: 'post',
        params: {userId}
    })
}

export function updateUserInfo(data) {
    return request({
        url: '/web/UserCenter/updateUserInfo',
        method: 'post',
        data
    })
}

// 检查是否关注某用户
export function isFocus(focusUserId) {
    return request({
        url: '/web/UserCenter/isFocus',
        method: 'post',
        params: {focusUserId}
    })
}

// 关注用户
export function focusUser(focusUserId) {
    return request({
        url: '/web/UserCenter/focus',
        method: 'post',
        params: {focusUserId}
    })
}

// 取消关注用户
export function cancelFocus(focusUserId) {
    return request({
        url: '/web/UserCenter/cancelFocus',
        method: 'post',
        params: {focusUserId}
    })
}

export function loadFocusList(params) {
    return request({
        url: '/web/UserCenter/loadFocusList',
        method: 'post',
        params
    })
}

export function loadFansList(params) {
    return request({
        url: '/web/UserCenter/loadFansList',
        method: 'post',
        params
    })
}

export function loadUserCollection(params) {
    return request({
        url: '/web/UserCenter/loadUserCollection',
        method: 'post',
        params
    })
}

/**
 * 加载用户内容列表（动态+招募统一分页）
 * @param {Object} params - { userId, type: 'all'|'dynamic'|'wanted', pageNo, pageSize }
 */
export function loadUserContentList(params) {
    return request({
        url: '/web/UserCenter/loadUserContentList',
        method: 'post',
        params
    })
}

export function uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
        url: '/web/file/upload',
        method: 'post',
        data: formData,
        headers: {'Content-Type': 'multipart/form-data'}
    })
}
