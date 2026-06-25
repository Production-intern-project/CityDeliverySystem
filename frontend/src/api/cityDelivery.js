import axios from 'axios'

const API_BASE = '/api'

export const buildingApi = {
  list: () => axios.get(`${API_BASE}/buildings`).then(res => res.data),
  warehouses: () => axios.get(`${API_BASE}/buildings/warehouses`).then(res => res.data),
  search: (name) => axios.get(`${API_BASE}/buildings/search`, { params: { name } }).then(res => res.data),
  nearest: (x, y) => axios.get(`${API_BASE}/buildings/nearest`, { params: { x, y } }).then(res => res.data)
}

export const roadNetworkApi = {
  data: () => axios.get(`${API_BASE}/road-network/data`).then(res => res.data),
  planPath: (startX, startY, startZ, endX, endY, endZ, type) =>
    axios.post(`${API_BASE}/road-network/plan-path`, {
      startX, startY, startZ, endX, endY, endZ, type
    }).then(res => res.data)
}

export const orderApi = {
  create: (data) => axios.post(`${API_BASE}/orders`, data).then(res => res.data),
  list: () => axios.get(`${API_BASE}/orders`).then(res => res.data),
  status: (id, status) => axios.put(`${API_BASE}/orders/${id}/status`, { status }).then(res => res.data)
}

export const resourceApi = {
  list: () => axios.get(`${API_BASE}/resources`).then(res => res.data),
  position: (id, x, y, z) => axios.put(`${API_BASE}/resources/${id}/position`, { x, y, z }).then(res => res.data)
}