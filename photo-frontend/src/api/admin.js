import request from '../utils/request'

export function getCheckCode() {
    return request({
        url: '/admin/account/checkCode',
        method: 'post'
    })
}

export function login(data) {
    return request({
        url: '/admin/account/login',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: data
    })
}

export function logout() {
    return request({
        url: '/admin/account/logout',
        method: 'post'
    })
}

// 公式参数相关
export function loadFormulaParams(params) {
    return request({
        url: '/admin/formulaParams/loadDataList',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: params
    })
}

// 敏感词相关
export function loadSensitiveWordsList(params) {
    return request({
        url: '/admin/sensitiveWords/loadDataList',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: params
    })
}

export function addSensitiveWords(data) {
    return request({
        url: '/admin/sensitiveWords/add',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: data
    })
}

export function updateSensitiveWords(data) {
    return request({
        url: '/admin/sensitiveWords/updateSensitiveWordsById',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: data
    })
}

export function deleteSensitiveWords(id) {
    return request({
        url: '/admin/sensitiveWords/deleteSensitiveWordsById',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: {id}
    })
}

// 类别相关
export function loadCategoryList(params) {
    return request({
        url: '/admin/categoryInfo/loadCategoryInfoList',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: params
    })
}

export function addCategory(data) {
    return request({
        url: '/admin/categoryInfo/add',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: data
    })
}

export function updateCategory(data) {
    return request({
        url: '/admin/categoryInfo/updateCategoryInfoByCategoryId',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: data
    })
}

export function deleteCategory(categoryId) {
    return request({
        url: '/admin/categoryInfo/deleteCategoryInfoByCategoryId',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: {categoryId}
    })
}

// 文件上传
export function uploadFile(file, type) {
    const formData = new FormData()
    formData.append('file', file)
    if (type) {
        formData.append('type', type)
    }
    return request({
        url: '/admin/file/upload',
        method: 'post',
        headers: {
            'Content-Type': 'multipart/form-data'
        },
        data: formData
    })
}

// 基础配置相关
export function loadBaseConfig(params) {
    return request({
        url: '/admin/baseConfig/loadDataList',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: params
    })
}

export function getBaseConfigByConfigKey(configKey) {
    return request({
        url: '/admin/baseConfig/getBaseConfigByConfigKey',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: {configKey}
    })
}

export function updateBaseConfigByConfigKey(data, configKey) {
    return request({
        url: '/admin/baseConfig/updateBaseConfigByConfigKey',
        method: 'post',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        params: {...data, configKey}
    })
}

export function updateBaseConfig(data) {
    return request({
        url: '/admin/baseConfig/addOrUpdateBatch',
        method: 'post',
        data: data
    })
}
