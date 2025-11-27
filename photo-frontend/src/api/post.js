import request from '../utils/request'

export function getPostList(params) {
    return request({
        url: '/web/postInfo/findListByParam',
        method: 'get',
        params
    })
}

export function getFollowPostList(params) {
    return request({
        url: '/web/postInfo/findFollowPostList',
        method: 'get',
        params
    })
}

export function getPostDetail(postId) {
    return request({
        url: '/web/postInfo/getPostInfoByPostId',
        method: 'get',
        params: {postId}
    })
}

export function addPost(formData) {
    return request({
        url: '/web/postInfo/add',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

export function updatePost(formData) {
    return request({
        url: '/web/postInfo/updatePostInfoByPostId',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

export function deletePost(postId) {
    return request({
        url: '/web/postInfo/deletePostInfoByPostId',
        method: 'post',
        params: {postId}
    })
}





