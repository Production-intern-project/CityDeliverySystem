import request from '@/utils/request'

export const loginApi = (data) => request.post('/api/auth/login', data)
export const registerApi = (data) => request.post('/api/auth/register', data)

export const getDashboard = () => request.get('/api/dashboard')
export const getResourcePage = () => request.get('/api/resources')

export const orderApi = {
  create: (data) => request.post('/api/orders', data),
  list: () => request.get('/api/orders'),
  status: (id, status) => request.put(`/api/orders/${id}/status`, { status }),
  planRoute: (data) => request.post('/api/orders/plan-route', data),
}

export const resourceApi = {
  list: () => request.get('/api/resources'),
}

export const buildingApi = {
  list: (page, size, name) => request.get('/api/buildings', { page, size, name }),
  warehouses: () => request.get('/api/buildings/warehouses'),
}

export const roadNetworkApi = {
  data: () => request.get('/api/road-network/data'),
}
