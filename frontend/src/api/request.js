import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 60000
})

// 请求拦截: 携带 JWT Token
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('gm_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截: 统一处理业务码
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      localStorage.removeItem('gm_token')
      localStorage.removeItem('gm_user')
      ElMessage.error(res.message || '登录已过期, 请重新登录')
      window.location.href = '/login'
      return Promise.reject(new Error(res.message))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      localStorage.removeItem('gm_token')
      localStorage.removeItem('gm_user')
      window.location.href = '/login'
      ElMessage.error('未登录或登录已过期')
    } else {
      ElMessage.error(error.response?.data?.message || '网络异常, 请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
