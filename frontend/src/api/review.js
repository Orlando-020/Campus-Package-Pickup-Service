import request from '@/utils/request'

/**
 * 提交订单评价。
 * @param {{ order_id: number, score: number, content?: string }} data
 */
export function submitReview(data) {
  return request.post('/api/review', data)
}

/**
 * 查询某订单的双向评价。
 */
export function getOrderReviews(orderId) {
  return request.get(`/api/review/order/${orderId}`)
}
