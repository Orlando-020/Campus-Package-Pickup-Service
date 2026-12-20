import request from '@/utils/request'

/**
 * 发布方提交对跑腿员的评价；评价后订单进入 REVIEWED。
 * @param {{ order_id: number, score: number, content?: string, anonymous?: boolean }} data
 */
export function submitReview(data) {
  return request.post('/api/review', data)
}

/**
 * 查询某订单的评价（当前业务为发布方评价跑腿员）。
 */
export function getOrderReviews(orderId) {
  return request.get(`/api/review/order/${orderId}`)
}
