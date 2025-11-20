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

// 发布评论（主评论或回复评论）
export function postComment({postId, content, replyCommentId, imgPath}) {
    const data = new URLSearchParams()
    if (postId !== undefined) data.append('postId', postId)
    if (content !== undefined) data.append('content', content)
    if (replyCommentId !== undefined && replyCommentId !== null) data.append('replyCommentId', replyCommentId)
    if (imgPath) data.append('imgPath', imgPath)

    return request({
        url: '/web/comment/postComment',
        method: 'post',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        data
    })
}
