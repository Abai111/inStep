import axios from 'axios'

const request = axios.create({
    baseURL: '',
    timeout: 10000,
    withCredentials: true
})

request.interceptors.request.use(
    config => {
        try {
            const token = window.localStorage.getItem('token')
            if (token) {
                if (!config.headers) config.headers = {}
                config.headers['token'] = token
            }
        } catch (e) {
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

request.interceptors.response.use(
    response => {
        const res = response.data
        if (res.status === 'success' || res.code === 200) {
            return res.data
        } else {
            // 保留完整的响应数据，以便前端能够获取错误信息
            const error = new Error(res.info || '请求失败')
            error.response = response
            return Promise.reject(error)
        }
    },
    error => {
        return Promise.reject(error)
    }
)

export default request






