import request from '../utils/request'

// 招募信息分页查询
export function findWantedListByParam(params) {
    return request({
        url: '/web/wanted/findListByParam',
        method: 'get',
        params
    })
}

// 招募信息详情查询
export function findWantedInfoByWantedId(wantedId) {
    return request({
        url: '/web/wanted/findWantedInfoByWantedId',
        method: 'get',
        params: {wantedId}
    })
}
