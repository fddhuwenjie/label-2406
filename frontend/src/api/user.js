import axios from 'axios'

// API基础URL - 根据环境变量配置
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 用户注册
export const register = (data) => {
  return api.post('/api/users/register', data)
}

// 用户登录
export const login = (data) => {
  return api.post('/api/users/login', data)
}

// 获取用户信息
export const getUserById = (id) => {
  return api.get(`/api/users/${id}`)
}

// 根据用户名获取用户信息
export const getUserByUsername = (username) => {
  return api.get(`/api/users/username/${username}`)
}

// 健康检查（用于跨域测试）
export const healthCheck = () => {
  return api.get('/api/users/health')
}

export const updateUser = (id, data) => {
  return api.put(`/api/users/${id}`, data)
}

export default api
