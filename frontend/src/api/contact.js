import request from '@/utils/request'

/**
 * 发布方或接单方联系管理员。
 * @param {{ orderId?: number, content: string }} data orderId 可选；不为空时必须是当前用户参与的订单
 */
export function createContactMessage(data) {
  return request.post('/api/contact', data)
}

/**
 * 查看当前用户自己的联系管理员记录及管理员回复。
 * @param {{ orderId?: number }} params
 */
export function getMyContactMessages(params = {}) {
  return request.get('/api/contact/my', { params })
}
