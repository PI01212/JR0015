import request from '@/utils/request'

export function getActivityList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/activity/getActivityList',
        method: 'post',
        data: params
    })
}
export function addActivity(activity) {
    return request({
        url: '/activity/addActivity',
        method: 'post',
        data: activity
    })
}
export function deleteActivity(id) {
    return request({
        url: `/activity/deleteActivity?id=${id}`,
        method: 'delete'
    })
}

export function updateActivity(activity) {
    return request({
        url: '/activity/updateActivity',
        method: 'patch',
        data: activity
    })
}
export function getAllActivity() {
    return request({
        url: '/activity/getAllActivity',
        method: 'get'
    })
}