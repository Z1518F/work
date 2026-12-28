import axios from 'axios'
import { ElMessage } from 'element-plus'

// Axios 实例：统一前缀 /api，请求拦截器自动附加 Token，响应拦截器统一处理业务码与 401
const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body.data
    }
    const msg = (body && body.message) || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  },
  (error) => {
    const status = error.response && error.response.status
    const body = error.response && error.response.data
    const msg = (body && body.message) || '网络异常，请稍后重试'
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (!window.location.pathname.startsWith('/login')) {
        ElMessage.error(msg)
        window.location.href = '/login'
      } else {
        ElMessage.error(msg)
      }
    } else {
      ElMessage.error(msg)
    }
    return Promise.reject(error)
  }
)

export default service
