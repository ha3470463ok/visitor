import request from '@/utils/request'

// 查询访客申请列表
export function listApply(query) {
  return request({
    url: '/visitor/apply/list',
    method: 'get',
    params: query
  })
}

// 查询访客申请详细
export function getApply(applyId) {
  return request({
    url: '/visitor/apply/' + applyId,
    method: 'get'
  })
}

// 新增访客申请
export function addApply(data) {
  return request({
    url: '/visitor/apply',
    method: 'post',
    data: data
  })
}

// 修改访客申请
export function updateApply(data) {
  return request({
    url: '/visitor/apply',
    method: 'put',
    data: data
  })
}

// 删除访客申请
export function delApply(applyId) {
  return request({
    url: '/visitor/apply/' + applyId,
    method: 'delete'
  })
}

// 访客预约审批
export function audit(data){
  return request({
    url: '/visitor/apply/audit',
    method: 'post',
    data: data
  })
}

// 访客预约主管批准
export function submit(data){
  return request({
    url: '/visitor/apply/submit',
    method: 'post',
    data: data
  })
}

// 扫二维码放行或完结
export function scanQrForAllow(applyCode){
  return request({
    url: '/visitor/apply/scanQrForAllow/' + applyCode,
    method: 'get'
  })
}

// 废弃申请
export function discard(data){
  return request({
    url: '/visitor/apply/discard',
    method: 'post',
    data: data
  })
}