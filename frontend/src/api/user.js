import request from '@/utils/request'

/**
 * 用户登录。
 * @param {{ username: string, password: string }} data 登录表单
 */
export function login(data) {
  return request.post('/api/user/login', data)
}

/**
 * 用户注册；需要先完成滑动验证码并把 captchaId、captchaX 一并提交。
 * @param {{ username: string, password: string, nickname?: string, phone?: string, role?: string, captchaId: string, captchaX: number }} data 注册表单
 */
export function register(data) {
  return request.post('/api/user/register', data)
}

/**
 * 查询当前登录用户信息。
 */
export function getInfo() {
  return request.get('/api/user/info')
}

/**
 * 普通用户提交跑腿员认证申请；申请必须有联系电话，可传 phone 或在资料中已有电话。
 * @param {{ phone?: string }} data
 */
export function applyRunner(data = {}) {
  return request.post('/api/user/runner/apply', data)
}

/**
 * 修改当前用户资料。
 * @param {{ nickname?: string, phone?: string, avatar?: string }} data 需要更新的字段
 */
export function updateProfile(data) {
  return request.put('/api/user/profile', data)
}

/**
 * 修改当前登录用户密码。
 * @param {{ oldPassword: string, newPassword: string }} data
 */
export function changePassword(data) {
  return request.put('/api/user/password', data)
}

/**
 * 注销当前账户，需要登录密码和有效的滑动验证码。
 * @param {{ password: string, captchaId: string, captchaX: number }} data
 */
export function deleteAccount(data) {
  return request.delete('/api/user/account', { data })
}
