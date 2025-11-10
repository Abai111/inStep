import request from '../utils/request'

/**
 * 记录用户操作（点赞、收藏等）
 * @param {Number} actionType - 0:评论点赞 1:讨厌评论 2:帖子点赞 3:帖子收藏
 * @param {String} postId - 帖子ID
 * @param {Number} commentId - 评论ID（可选）
 */
export function doAction(actionType, postId, commentId = null) {
    return request({
        url: '/web/userAction/doAction',
        method: 'post',
        params: {
            actionType,
            postId,
            commentId
        }
    })
}
