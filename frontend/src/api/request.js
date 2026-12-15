import axios from 'axios'

// 统一请求实例：开发环境下 /api 由 Vite 代理到 Spring Boot（8080）
const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

// 后续在此补充：请求头注入 JWT、响应错误统一处理

export default request
