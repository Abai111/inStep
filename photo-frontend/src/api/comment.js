import request from '../utils/request'

export function loadComment({postId, pageNo = 1, orderType = 0}) {
    return request({
        url: '/web/comment/loadComment',
        method: 'get',
        params: {postId, pageNo, orderType}
    })
}

export function loadMoreChildComments({commentId, pageNo, loadCount}) {
    return request({
        url: '/web/comment/loadMoreChildComments',
        method: 'get',
        params: {commentId, pageNo, loadCount}
    })
}
