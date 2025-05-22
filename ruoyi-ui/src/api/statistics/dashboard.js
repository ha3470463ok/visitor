import request from '@/utils/request'

// 统计本月预约的每天数量
export function tjDailyNum() {
  return request({
    url: '/dashboard/tjDailyNum',
    method: 'get'
  })
}

// 统计本周预约的每天数量
export function tjWeeklyNum() {
  return request({
    url: '/dashboard/tjWeeklyNum',
    method: 'get'
  })
}

// 查询各个环节下面的统计数量
export function tjNumPeerTodo() {
	return request({
		url: '/dashboard/tjNumPeerTodo',
		method: 'get'
	})
}

export function tjNumBetweenDate(query) {
	return request({
		url: '/dashboard/tjNumBetweenDate',
		method: 'get',
    params: query
	})
}