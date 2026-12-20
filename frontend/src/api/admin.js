import request from '@/utils/request'

// 管理员-用户管理
export function getAdminUsers(params) {
  return request.get('/api/admin/user/list', { params })
}

export function updateUserStatus(id, data) {
  return request.put(`/api/admin/user/${id}/status`, data)
}

export function updateUserRole(id, data) {
  return request.put(`/api/admin/user/${id}/role`, data)
}

// 管理员-跑腿员审核
export function getPendingRunners() {
  return request.get('/api/admin/runner/pending')
}

export function auditRunner(id, data) {
  return request.put(`/api/admin/runner/${id}/cert`, data)
}

// 管理员-联系消息
export function getAdminContacts(params) {
  return request.get('/api/admin/contact/list', { params })
}

export function replyAdminContact(id, data) {
  return request.put(`/api/admin/contact/${id}/reply`, data)
}

// 管理员-订单总览
export function getAdminOrders(params) {
  return request.get('/api/admin/order/list', { params })
}

export function updateAdminOrderStatus(id, data) {
  return request.put(`/api/admin/order/${id}/status`, data)
}

// 管理员-数据统计
export function getStatsOverview() {
  return request.get('/api/admin/stats/overview')
}

export function getTaskTypeDistribution() {
  return request.get('/api/admin/stats/task-type-dist')
}

export function getDailyOrders(days = 7) {
  return request.get('/api/admin/stats/daily-orders', { params: { days } })
}

export function getRunnerRank(limit = 10) {
  return request.get('/api/admin/stats/runner-rank', { params: { limit } })
}
