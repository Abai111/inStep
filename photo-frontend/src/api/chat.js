import request from '../utils/request'

export function getSessionList(params = {}) {
    return request({
        url: '/web/chat/getSessionList',
        method: 'get',
        params
    })
}

export function getHistoryMessages(params) {
    return request({
        url: '/web/chat/getHistoryMessages',
        method: 'get',
        params
    })
}

function buildFormData(data = {}) {
    const body = new URLSearchParams()
    Object.entries(data).forEach(([key, value]) => {
        if (value !== undefined && value !== null) body.append(key, value)
    })
    return body
}

export function sendMessage(data) {
    return request({
        url: '/web/chat/sendMessage',
        method: 'post',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        data: buildFormData(data)
    })
}

export function sendImage(data) {
    return request({
        url: '/web/chat/sendImage',
        method: 'post',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        data: buildFormData(data)
    })
}

export function uploadChatImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
        url: '/web/chat/uploadImage',
        method: 'post',
        data: formData
    })
}

export function markAsRead(data) {
    return request({
        url: '/web/chat/markAsRead',
        method: 'post',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        data: buildFormData(data)
    })
}
