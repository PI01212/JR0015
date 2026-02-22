import request from '@/utils/request'

export function getGoodsList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/goods/getGoodsList',
        method: 'post',
        data: params
    })
}
export function addGoods(user) {
    return request({
        url: '/goods/addGoods',
        method: 'post',
        data: user
    })
}
export function deleteGoods(id) {
    return request({
        url: `/goods/deleteGoods?id=${id}`,
        method: 'delete'
    })
}

export function updateGoods(goods) {
    return request({
        url: '/goods/updateGoods',
        method: 'patch',
        data: goods
    })
}
export function getAllGoods() {
    return request({
        url: '/goods/getAllGoods',
        method: 'get'
    })
}
// 根据标签查询商品
export function getGoodsByTags(tags, operator = 'OR', pageNum = 1, pageSize = 10) {
  return request({
    url: '/goods/byTags',
    method: 'get',
    params: {
      tags,
      operator,
      pageNum,
      pageSize
    }
  })
}

// 获取所有可用标签
export function getAllTags() {
  return request({
    url: '/goods/tags/all',
    method: 'get'
  })
}

// // 获取商品详情（包含标签）
// export function getGoodsDetail(id) {
//   return request({
//     url: `/goods/${id}`,
//     method: 'get'
//   })
// }
// 批量更新商品标签 - 确保这个函数存在
export function batchUpdateTags(goodsTagsMap) {
  return request({
    url: '/goods/batchUpdateTags',
    method: 'post',
    data: goodsTagsMap
  })
}
// 获取商品详情 - 修正为正确的API路径
export function getGoodsDetail(id) {
  return request({
    url: `/goods/getGoodsDetail/${id}`,
    method: 'get'
  })
}