import request from '@/utils/request'

export function getProductList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/carproduct/getProductList',
        method: 'post',
        data: params
    })
}
export function addProduct(product) {
    return request({
        url: '/carproduct/addProduct',
        method: 'post',
        data: product
    })
}
export function deleteProduct(id) {
    return request({
        url: `/carproduct/deleteProduct?id=${id}`,
        method: 'delete'
    })
}

export function updateProduct(product) {
    return request({
        url: '/carproduct/updateProduct',
        method: 'patch',
        data: product
    })
}