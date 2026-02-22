import request from '@/utils/request'

export function getArticleList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/article/getArticleList',
        method: 'post',
        data: params
    })
}
export function addArticle(article) {
    return request({
        url: '/article/addArticle',
        method: 'post',
        data: article
    })
}
export function deleteArticle(id) {
    return request({
        url: `/article/deleteArticle?id=${id}`,
        method: 'delete'
    })
}

export function updateArticle(article) {
    return request({
        url: '/article/updateArticle',
        method: 'patch',
        data: article
    })
}
export function getArticle() {
    return request({
        url: '/article/getArticle',
        method: 'get'
    })
}
export function getArticleDetail(id) {
    return request({
        url: '/article/getArticleDetail',
        method: 'get',
        params: { id: id }  // 使用params传递查询参数
    })
}