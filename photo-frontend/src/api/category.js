import request from '../utils/request'

export function getCategoryList(params) {
    return request({
        url: '/admin/categoryInfo/loadCategoryInfoList',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: params
    })
}






