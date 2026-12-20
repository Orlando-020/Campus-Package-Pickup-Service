import request from '@/utils/request'

/**
 * 接单大厅分页查询。
 * @param {{ pageNum: number, pageSize: number, task_type_id?: number, sortBy?: string, sortOrder?: string }} params
 */
export function getHallOrders(params) {
  return request.get('/api/order/hall', { params })
}

/**
 * 发布订单。
 * @param {{ task_type_id: number, reward: number, pickup_addr: string, delivery_addr: string, expect_time: string, remark?: string, contact: string, waybill_photo?: string }} data
 */
export function publishOrder(data) {
  return request.post('/api/order', data)
}

/**
 * 查询订单详情（含轨迹）。
 */
export function getOrderDetail(id) {
  return request.get(`/api/order/${id}`)
}

/**
 * 发布方取消订单；ACCEPTED 状态取消需要传 reason。
 */
export function cancelOrder(id, data = {}) {
  return request.put(`/api/order/${id}/cancel`, data)
}

/**
 * 确认送达/收货：发布方或接单跑腿员各自确认；双方都确认后 DELIVERING → DONE。
 */
export function confirmOrder(id) {
  return request.put(`/api/order/${id}/confirm`)
}

/**
 * 已认证跑腿员抢单（PENDING → ACCEPTED）。
 */
export function grabOrder(id) {
  return request.put(`/api/order/${id}/grab`)
}

/**
 * 当前接单跑腿员开始配送（ACCEPTED → DELIVERING），可携带送达照片 URL。
 * @param {{ delivery_photo?: string }} data
 */
export function deliverOrder(id, data = {}) {
  return request.put(`/api/order/${id}/deliver`, data)
}

/**
 * 我发布的订单分页查询。
 */
export function getMyPublishedOrders(params) {
  return request.get('/api/order/my-published', { params })
}

/**
 * 我接的单分页查询（已认证跑腿员）。
 */
export function getMyTakenOrders(params) {
  return request.get('/api/order/my-taken', { params })
}
