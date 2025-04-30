import request from '@/utils/request'

// 查询访客审核记录列表
export function list(query) {
  return request({
    url: '/visitor/applyReview/list',
    method: 'get',
    params: query
  })
}