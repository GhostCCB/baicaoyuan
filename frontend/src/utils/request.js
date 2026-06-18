import axios from 'axios'
import { ElMessage } from 'element-plus'
import { createApiError, normalizeApiError } from '@/utils/apiError'
import { buildLoginRedirectUrl } from '@/utils/authRedirect'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
})

request.interceptors.request.use(
  (config) => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8'
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    let res = response.data
    if (typeof res === 'string') {
      res = res ? JSON.parse(res) : res
    }
    if (res.code === '200') {
      return res
    }
    return Promise.reject(createApiError(res, response.status))
  },
  (error) => {
    const apiError = normalizeApiError(error)
    if (error.response) {
      const { status } = error.response
      // 401 只处理跳转，不弹窗（避免重复弹窗）
      if (status === 401) {
        localStorage.removeItem('token')
        window.location.href = buildLoginRedirectUrl(window.location)
      } else if (status === 403) {
        ElMessage.warning(apiError.message || '无权执行该操作')
      }
    }
    // 其他错误不弹窗，由调用方处理
    return Promise.reject(apiError)
  }
)

export default request
