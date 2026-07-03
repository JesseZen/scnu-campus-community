import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const service = axios.create({
  baseURL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export function parseApiError(error) {
  return error?.response?.data?.userTip || error?.response?.data?.errorMessage || error?.response?.data?.message || error?.message || ''
}

service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    const token = userStore.token
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (response.config.responseType === 'blob') {
      return res
    }
    if (res.code !== 200 && res.code !== 0) {
      const requestUrl = response.config?.url || ''
      if (!requestUrl.includes('/auth/login')) {
        ElMessage.error(res.message || '请求失败')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    const requestUrl = error?.config?.url || ''
    if (requestUrl.includes('/auth/login')) {
      return Promise.reject(error)
    }

    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error(parseApiError(error) || '登录已过期，请重新登录')
          const userStore = useUserStore()
          userStore.logout()
          router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
          break
        case 403:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求资源不存在')
          break
        case 500:
          ElMessage.error(parseApiError(error) || '服务器错误')
          break
        default:
          ElMessage.error(parseApiError(error) || '请求失败')
      }
    } else if (error.request) {
      ElMessage.error('网络连接失败，请检查网络')
    } else {
      ElMessage.error('请求配置错误')
    }
    return Promise.reject(error)
  }
)

export default service
