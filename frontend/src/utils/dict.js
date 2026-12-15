export const ROLE_OPTIONS = [
  { label: '普通用户', value: 'USER' },
  { label: '跑腿员', value: 'RUNNER' },
  { label: '管理员', value: 'ADMIN' },
]

export const ROLE_LABELS = {
  USER: '普通用户',
  RUNNER: '跑腿员',
  ADMIN: '管理员',
}

export const CERT_STATUS_MAP = {
  0: { label: '未认证', type: 'info' },
  1: { label: '待审核', type: 'warning' },
  2: { label: '已通过', type: 'success' },
  3: { label: '已驳回', type: 'danger' },
}

export const ACCOUNT_STATUS_MAP = {
  0: { label: '已禁用', type: 'danger' },
  1: { label: '正常', type: 'success' },
}

export const ORDER_STATUS_MAP = {
  PENDING: { label: '待接单', type: 'info', effect: 'light' },
  ACCEPTED: { label: '已接单', type: 'warning', effect: 'light' },
  DELIVERING: { label: '配送中', type: 'primary', effect: 'light' },
  DONE: { label: '待评价', type: 'success', effect: 'light' },
  REVIEWED: { label: '已评价', type: 'success', effect: 'dark' },
  CANCELLED: { label: '已取消', type: 'danger', effect: 'light' },
}

export const ORDER_STATUS_OPTIONS = Object.entries(ORDER_STATUS_MAP).map(([value, meta]) => ({
  value,
  label: meta.label,
}))

export const REVIEW_ROLE_TYPE_LABELS = {
  USER_TO_RUNNER: '发布者评价跑腿员',
  RUNNER_TO_USER: '跑腿员评价发布者',
}

export function getRoleLabel(role) {
  return ROLE_LABELS[role] || '未知角色'
}

export function getRoleTagType(role) {
  if (role === 'ADMIN') return 'danger'
  if (role === 'RUNNER') return 'warning'
  return 'info'
}

export function getCertStatusMeta(certStatus) {
  return CERT_STATUS_MAP[certStatus] || { label: '未知', type: 'info' }
}

export function getAccountStatusMeta(status) {
  return ACCOUNT_STATUS_MAP[status] || { label: '未知', type: 'info' }
}

export function getOrderStatusMeta(status) {
  return (
    ORDER_STATUS_MAP[status] || {
      label: status || '未知',
      type: 'info',
      effect: 'light',
    }
  )
}
