import request from '@/utils/request'

// 查询访客申请记录列表
export function list(query) {
  return request({
    url: '/visitor/applyRecord/list',
    method: 'get',
    params: query
  })
}