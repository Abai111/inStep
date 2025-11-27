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

// 别名导出，用于发布页面
export const getWantedDetail = findWantedInfoByWantedId

// 添加招募
export function addWanted(formData) {
    return request({
        url: '/web/wanted/add',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 更新招募
export function updateWanted(formData) {
    return request({
        url: '/web/wanted/updateWantedInfoByWantedId',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 删除招募
export function deleteWanted(wantedId) {
    return request({
        url: '/web/wanted/deleteWantedInfoByWantedId',
        method: 'post',
        params: {wantedId}
    })
}
