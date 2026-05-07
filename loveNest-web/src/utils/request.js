import axios from 'axios'
import { Message } from 'element-ui'
import router from '@/router'
import store from '@/store'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 15000
})

request.interceptors.request.use(
  config => {
    const token = store.state.accessToken
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      Message.error(res.message || '请求失败')
      const isRefreshRequest = response.config && response.config.url === '/auth/refresh'
      if (res.code === 401 && !isRefreshRequest) {
        store.dispatch('logout')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  async error => {
    const config = error.config || {}
    const isRefreshRequest = config.url === '/auth/refresh'
    if (error.response && error.response.status === 401 && !config._retry && !isRefreshRequest) {
      config._retry = true
      const refreshed = await store.dispatch('refreshToken')
      if (refreshed) {
        config.headers['Authorization'] = 'Bearer ' + store.state.accessToken
        return request(config)
      }
      store.dispatch('logout')
      router.push('/login')
    }
    Message.error('网络错误，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
