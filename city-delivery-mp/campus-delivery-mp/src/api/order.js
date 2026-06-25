import { get, post, put } from '@/utils/request'

function mapStatus(s) {
  const m = {
    PENDING: 'PENDING',
    PREPARING: 'PREPARING',
    DISPATCHED: 'DISPATCHED',
    DELIVERING: 'DELIVERING',
    COMPLETED: 'COMPLETED',
    CANCELLED: 'CANCELLED'
  }
  return m[s] || s
}

function normalizeOrder(o) {
  if (!o) return o
  return {
    ...o,
    status: mapStatus(o.status),
    deliveryType: o.deliveryType || 'ground',
    createdAt: o.createTime,
    updatedAt: o.updateTime
  }
}

export function createOrder(data) {
  return post('/orders', data).then(res => {
    res.data = normalizeOrder(res.data)
    return res
  })
}

export function cancelOrder(orderId) {
  return put(`/orders/${orderId}/status`, { status: 'CANCELLED' })
}

export function getOrderList(params) {
  return get('/orders', params).then(res => {
    if (Array.isArray(res.data)) {
      res.data = res.data.map(normalizeOrder)
    }
    return res
  })
}

export function getOrderDetail(orderId) {
  return get(`/orders/${orderId}`).then(res => {
    res.data = normalizeOrder(res.data)
    return res
  })
}

export function payOrder(orderId) {
  return put(`/orders/${orderId}/status`, { status: 'PAID' })
}

export function confirmOrder(orderId) {
  return put(`/orders/${orderId}/status`, { status: 'COMPLETED' })
}
