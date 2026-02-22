import request from '@/utils/request'
export function getCommentFromArticle(id) {
    return request({
        url: '/comment/getCommentFromArticle',
        method: 'get',
        params: { id: id }  // 使用params传递查询参数
    })
}
export function addComment(comment) {
    return request({
        url: '/comment/addComment',
        method: 'post',
        data: comment
    })
}