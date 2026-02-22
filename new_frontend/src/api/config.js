import request from '@/utils/request'

export function getImageUrl() {
    return request({
        url: '/config/getImageURL',
        method: 'get'
    })
}
export function getConfigList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/config/getConfigList',
        method: 'post',
        data: params
    })
}
export function addConfig(config) {
    return request({
        url: '/config/addConfig',
        method: 'post',
        data: config
    })
}
export function deleteConfig(id) {
    return request({
        url: `/config/deleteConfig?id=${id}`,
        method: 'delete'
    })
}

export function updateConfig(config) {
    return request({
        url: '/config/updateConfig',
        method: 'patch',
        data: config
    })
}