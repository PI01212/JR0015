import request from '@/utils/request'

export function getOrderList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/order/getOrderList',
        method: 'post',
        data: params
    })
}
export function deleteOrder(id) {
    return request({
        url: `/order/deleteOrder?id=${id}`,
        method: 'delete'
    })
}

export function updateOrder(order) {
    return request({
        url: '/order/updateOrder',
        method: 'patch',
        data: order
    })
}
export function addOrder(order) {
    return request({
        url: '/order/addOrder',
        method: 'post',
        data: order
    })
}