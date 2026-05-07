import axios from 'axios'
import request from '@/utils/request'

// Auth
export const authAPI = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  refresh: (refreshToken) => request.post('/auth/refresh', { refreshToken })
}

// User
export const userAPI = {
  getProfile: () => request.get('/user/profile'),
  updateProfile: (data) => request.put('/user/profile', data),
  changePassword: (data) => request.put('/user/password', data)
}

// Share
export const shareAPI = {
  create: (data) => request.post('/share/create', data),
  getCurrent: () => request.get('/share/current'),
  disable: () => request.delete('/share/current')
}

// Public (no auth - separate axios instance)
const publicRequest = axios.create({
  baseURL: '/api/v1',
  timeout: 15000
})

export const publicAPI = {
  access: (token, password) => publicRequest.post('/public/access', { token, password }),
  getDashboard: (token) => publicRequest.get('/public/dashboard', { params: { token } }),
  getTree: (token) => publicRequest.get('/public/tree', { params: { token } }),
  getMoments: (token, params) => publicRequest.get('/public/moments', { params: { token, ...params } })
}

// Moments
export const momentAPI = {
  list: (params) => request.get('/moments', { params }),
  get: (id) => request.get(`/moments/${id}`),
  create: (data) => request.post('/moments', data),
  update: (id, data) => request.put(`/moments/${id}`, data),
  delete: (id) => request.delete(`/moments/${id}`)
}

// Letters
export const letterAPI = {
  list: (params) => request.get('/letters', { params }),
  get: (id) => request.get(`/letters/${id}`),
  create: (data) => request.post('/letters', data),
  delete: (id) => request.delete(`/letters/${id}`)
}

// Anniversaries
export const anniversaryAPI = {
  list: () => request.get('/anniversaries'),
  create: (data) => request.post('/anniversaries', data),
  update: (id, data) => request.put(`/anniversaries/${id}`, data),
  delete: (id) => request.delete(`/anniversaries/${id}`)
}

// Albums
export const albumAPI = {
  list: () => request.get('/albums'),
  get: (id) => request.get(`/albums/${id}`),
  create: (data) => request.post('/albums', data),
  delete: (id) => request.delete(`/albums/${id}`),
  addPhoto: (id, url, caption) => request.post(`/albums/${id}/photos`, { url, caption })
}

// Wishes
export const wishAPI = {
  list: () => request.get('/wishes'),
  create: (data) => request.post('/wishes', data),
  update: (id, data) => request.put(`/wishes/${id}`, data),
  updateStatus: (id, status) => request.put(`/wishes/${id}/status`, { status }),
  delete: (id) => request.delete(`/wishes/${id}`)
}

// Capsules
export const capsuleAPI = {
  list: () => request.get('/capsules'),
  create: (data) => request.post('/capsules', data),
  delete: (id) => request.delete(`/capsules/${id}`)
}

// Diary
export const diaryAPI = {
  list: (params) => request.get('/diary', { params }),
  calendar: (params) => request.get('/diary/calendar', { params }),
  create: (data) => request.post('/diary', data),
  update: (id, data) => request.put(`/diary/${id}`, data),
  delete: (id) => request.delete(`/diary/${id}`)
}

// Tree
export const treeAPI = {
  getState: () => request.get('/tree/state')
}

// Dashboard
export const dashboardAPI = {
  get: () => request.get('/dashboard')
}

// File
export const fileAPI = {
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
