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





