import request from '../utils/request'

export function searchAll(params) {
    return request({
        url: '/web/search/searchAll',
        method: 'get',
        params
    })
}

export function searchPosts(params) {
    return request({
        url: '/web/search/searchPosts',
        method: 'get',
        params
    })
}

export function searchWanteds(params) {
    return request({
        url: '/web/search/searchWanteds',
        method: 'get',
        params
    })
}

export function searchUsers(params) {
    return request({
        url: '/web/search/searchUsers',
        method: 'get',
        params
    })
}

export function getHotKeywords(params) {
    return request({
        url: '/web/search/getHotKeywords',
        method: 'get',
        params
    })
}

export function getSearchHistory() {
    return request({
        url: '/web/search/getSearchHistory',
        method: 'get'
    })
}

export function saveSearchHistory(params) {
    return request({
        url: '/web/search/saveSearchHistory',
        method: 'get',
        params
    })
}
