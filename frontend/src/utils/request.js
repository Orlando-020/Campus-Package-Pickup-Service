import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * Axios 实例：baseURL 留空，接口统一写完整的 /api/... 路径；
 * 开发环境由 vite.config.js 把 /api 代理到 http://localhost:8080。
 */
const request = axios.create({
  baseURL: '',
  timeout: 10000,
})

const AUTH_STORAGE_KEYS = ['token', 'userInfo', 'role']

function clearAuthStorage() {
  AUTH_STORAGE_KEYS.forEach((key) => localStorage.removeItem(key))
}

// 请求拦截器：自动从 localStorage 读取 token 并携带 Authorization
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

// 响应拦截器：
// 1. HTTP 2xx 时校验统一响应中的 code，非 200 提示并 reject；
// 2. HTTP 401 清理登录态并跳转 /login；
// 3. HTTP 403 提示无权限；
// 4. 其余错误优先展示后端 message。
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code !== 200) {
        const message = res.message || '请求失败'
        ElMessage.error(message)
        return Promise.reject(new Error(message))
      }
      // 保留统一响应结构 { code, message, data }，由调用方取 res.data
      return res
    }
    return res
  },
  (error) => {
    const response = error.response
    if (!response) {
      ElMessage.error(
        error.code === 'ECONNABORTED' || /timeout/i.test(error.message || '')
          ? '请求超时，请稍后重试'
          : '网络异常，请稍后重试',
      )
      return Promise.reject(error)
    }

    const { status, data } = response
    const message = data?.message || '请求失败'

    if (status === 401) {
      clearAuthStorage()
      ElMessage.error(data?.message || '登录已过期，请重新登录')
      // 使用整页跳转，确保 Pinia 内存中的登录态同步重置；当前已在登录页时不重复刷新
      if (window.location.pathname !== '/login') {
        window.location.replace('/login')
      }
    } else if (status === 403) {
      ElMessage.error(data?.message || '无权限执行该操作')
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(new Error(message))
  },
)

export default request
