import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true // 允许携带 Cookie (兼容旧版)
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    // 从当前角色的 userInfo 中获取 token
    const token = userStore.userInfo?.token
    if (token) {
      config.headers['X-Auth-Token'] = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 如果 code 为 200，说明业务成功
    if (res.code === 200) {
      return res
    } else {
      // 业务报错处理
      ElMessage.error(res.message || '系统异常')
      return Promise.reject(new Error(res.message || 'Error'))
    }
  },
  error => {
    // 捕获权限相关的 HTTP 状态
    if (error.response && error.response.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      // 可以在这里触发跳转到登录页的操作
      window.location.href = '/login'
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
