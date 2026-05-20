import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore, getStoredToken } from '@/store/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = getStoredToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => response.data,
  error => {
    const hideErrorMessage = Boolean(error.config?.hideErrorMessage)

    if (error.response) {
      const { status, data, config } = error.response
      const endpoint = config?.url || ''

      if (status === 401) {
        const userStore = useUserStore()
        userStore.logout()
        router.push('/login')
        if (!hideErrorMessage) {
          ElMessage.error('登录已过期，请重新登录')
        }
      } else if (status === 403) {
        if (!hideErrorMessage) {
          ElMessage.error('没有权限访问')
        }
      } else if (status === 404) {
        if (!hideErrorMessage) {
          ElMessage.error('请求的资源不存在')
        }
      } else if (status === 500) {
        if (!hideErrorMessage) {
          if (endpoint.includes('/chat/')) {
            ElMessage.error(data?.message || '聊天服务异常，请稍后重试')
          } else {
            ElMessage.error(data?.message || '服务器错误')
          }
        }
      } else {
        if (!hideErrorMessage) {
          ElMessage.error(data?.message || '请求失败')
        }
      }
    } else {
      if (!hideErrorMessage) {
        if (error.code === 'ECONNABORTED') {
          ElMessage.error('请求超时，请稍后重试')
        } else {
          ElMessage.error('网络错误，请检查网络连接')
        }
      }
    }

    return Promise.reject(error)
  }
)

export default request
