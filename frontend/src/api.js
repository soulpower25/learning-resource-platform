import axios from 'axios'
import { toast } from './toast'

const http = axios.create({
  baseURL: '',
  withCredentials: true,
  timeout: 30000
})

let redirecting = false

http.interceptors.response.use(
  response => {
    const json = response.data
    if (!json || typeof json.code === 'undefined') {
      return Promise.reject(new Error('服务响应异常（' + response.status + '）'))
    }
    if (json.code === 200) return json.data
    if (json.code === 401) {
      toast('请先登录')
      if (!redirecting && !window.location.hash.includes('/login')) {
        redirecting = true
        setTimeout(() => {
          window.location.hash = '#/login'
          redirecting = false
        }, 700)
      }
    }
    return Promise.reject(new Error(json.msg || '请求失败'))
  },
  error => {
    if (error.response && error.response.data && error.response.data.msg) {
      return Promise.reject(new Error(error.response.data.msg))
    }
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new Error('请求超时，请稍后重试'))
    }
    return Promise.reject(new Error('无法连接服务器，请确认服务已启动'))
  }
)

export function api(method, path, body) {
  const config = { method, url: path }
  if (body !== undefined && body !== null) {
    config.data = body
  }
  return http.request(config)
}

export const get = path => api('GET', path)
export const post = (path, body) => api('POST', path, body)
export const put = (path, body) => api('PUT', path, body)
export const del = path => api('DELETE', path)
