import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
api.interceptors.response.use(
  response => response.data,
  error => {
    const msg = error.response?.data?.message || error.message || '请求失败'
    if (error.response?.status === 403) {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      window.location.href = '/login'
    }
    return Promise.reject(new Error(msg))
  }
)

// ===== 认证 =====
export const register = (data) => api.post('/register', data)
export const login = (data) => api.post('/login', data)
export const getUserMenus = () => api.get('/user/menus')

// ===== 用户管理 =====
export const getUserList = (params) => api.get('/admin/users', { params })
export const addUser = (data) => api.post('/admin/users', data)
export const updateUser = (id, data) => api.put(`/admin/users/${id}`, data)
export const deleteUser = (id) => api.delete(`/admin/users/${id}`)
export const resetPassword = (id, data) => api.put(`/admin/users/${id}/password`, data)
export const toggleUserStatus = (id) => api.put(`/admin/users/${id}/status`)
export const getUserRoles = (id) => api.get(`/admin/users/${id}/roles`)
export const assignUserRoles = (data) => api.put('/admin/users/roles', data)

// ===== 角色管理 =====
export const getRoleList = () => api.get('/admin/roles')
export const addRole = (data) => api.post('/admin/roles', data)
export const updateRole = (id, data) => api.put(`/admin/roles/${id}`, data)
export const deleteRole = (id) => api.delete(`/admin/roles/${id}`)
export const getRoleMenus = (id) => api.get(`/admin/roles/${id}/menus`)
export const assignRoleMenus = (data) => api.put('/admin/roles/menus', data)

// ===== 菜单管理 =====
export const getMenuTree = () => api.get('/admin/menus/tree')
export const addMenu = (data) => api.post('/admin/menus', data)
export const updateMenu = (id, data) => api.put(`/admin/menus/${id}`, data)
export const deleteMenu = (id) => api.delete(`/admin/menus/${id}`)

// ===== 操作日志 =====
export const getLogList = (params) => api.get('/admin/logs', { params })
export const clearLogs = () => api.delete('/admin/logs')

// ===== 票务管理 =====
export const getTicketList = () => api.get('/admin/tickets')
export const addTicket = (data) => api.post('/admin/tickets', data)
export const updateTicket = (id, data) => api.put(`/admin/tickets/${id}`, data)
export const deleteTicket = (id) => api.delete(`/admin/tickets/${id}`)
export const toggleTicketStatus = (id) => api.put(`/admin/tickets/${id}/status`)

// ===== 抢票 =====
export const getOnSaleTickets = () => api.get('/tickets/on-sale')
export const buyTicket = (ticketId) => api.post(`/tickets/${ticketId}/buy`)
export const getMyOrders = (params) => api.get('/orders/my', { params })
export const getAllOrders = (params) => api.get('/admin/orders', { params })
