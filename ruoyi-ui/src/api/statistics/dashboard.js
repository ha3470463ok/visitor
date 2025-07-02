import request from '@/utils/request'

// 统计本月预约的每天数量
export function tjDailyNum() {
  return request({
    url: '/dashboard/tjDailyNum',
    method: 'get'
  })
}

// 统计本月预约访客人数
export function tjDailyVisitor() {
  return request({
    url: '/dashboard/tjDailyVisitor',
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

// 统计本周预约的访客人数
export function tjWeeklyVisitor() {
  return request({
    url: '/dashboard/tjWeeklyVisitor',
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

// 统计指定日期的每天数量
export function tjNumBetweenDate(query) {
	return request({
		url: '/dashboard/tjNumBetweenDate',
		method: 'get',
    params: query
	})
}

// 统计指定日期的访客数量
export function tjVisitorsBetweenDate(query) {
	return request({
		url: '/dashboard/tjVisitorsBetweenDate',
		method: 'get',
    params: query
	})
}