import request from '../utils/request'

export function getSmsCode(phone) {
    return request({
        url: '/web/account/getCode',
        method: 'get',
        params: {phone}
    })
}

export function loginByPassword({phone, password}) {
    return request({
        url: '/web/account/login',
        method: 'get',
        params: {phone, password}
    })
}

export function registerLoginByCode({phone, checkCode}) {
    return request({
        url: '/web/account/registerLoginByCode',
        method: 'get',
        params: {phone, checkCode}
    })
}

export function autoLogin() {
    return request({
        url: '/web/account/autoLogin',
        method: 'get'
    })
}

export function logout(token) {
    return request({
        url: '/web/account/logout',
        method: 'get',
        params: {token}
    })
}
