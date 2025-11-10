import request from '../utils/request'

export function getCategoryList() {
    return request({
        url: '/admin/categoryInfo/loadCategoryInfoList',
        method: 'get'
    })
}






