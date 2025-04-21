import request from '@/utils/request'

// 统计本月预约的每天数量
export function tjDailyNum() {
  return request({
    url: '/dashboard/tjDailyNum',
    method: 'get'
  })
}