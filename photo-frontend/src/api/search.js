import request from '../utils/request'

export function searchAll(keyword, pageNo, pageSize) {
    return request({
        url: '/web/search/all',
        method: 'post',
        params: {keyword, pageNo, pageSize}
    })
}

export function searchPosts(keyword, pageNo, pageSize) {
    return request({
        url: '/web/search/posts',
        method: 'post',
        params: {keyword, pageNo, pageSize}
    })
}

export function searchWanted(keyword, pageNo, pageSize) {
    return request({
        url: '/web/search/wanted',
        method: 'post',
        params: {keyword, pageNo, pageSize}
    })
}

export function searchUsers(keyword, pageNo, pageSize) {
    return request({
        url: '/web/search/users',
        method: 'post',
        params: {keyword, pageNo, pageSize}
    })
}

export function getSearchHistory() {
    return request({
        url: '/web/search/history',
        method: 'get'
    })
}

export function getHotKeywords(limit = 10) {
    return request({
        url: '/web/search/hotKeywords',
        method: 'get',
        params: {limit}
    })
}
