import axios from 'axios'
import tokenManager from '../utils/tokenManager'

// 创建axios实例
const service = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从内存中获取token
    const token = tokenManager.getToken()
    if (token) {
      config.headers.token = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    // 处理401错误
    if (error.response && error.response.status === 401) {
      // 清除token
      tokenManager.clearToken()
      tokenManager.clearUser()
      // 跳转到登录页
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default service
