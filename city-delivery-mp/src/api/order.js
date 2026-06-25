/**
 * 订单相关接口 - 城市配送版本
 * 对接后端 /api/orders/*
 */
import { get, post, put } from '@/utils/request'

/**
 * 城市配送订单状态映射
 * 后端: PENDING / DELIVERING / COMPLETED / CANCELLED
 * 前端: PENDING / DELIVERING / COMPLETED / CANCELLED
 */
function mapStatus(s) {
  const m = {
    PENDING: 'PENDING',
    DELIVERING: 'DELIVERING',
    COMPLETED: 'COMPLETED',
    CANCELLED: 'CANCELLED'
  }
  return m[s] || s
}

/**
 * 归一化单个订单
 */
function normalizeOrder(o) {
  if (!o) return o
  return {
    ...o,
    status: mapStatus(o.status),
  }
}

/**
 * 创建配送订单
 * @param {Object} data - { sourceBuildingId, targetBuildingId, warehouseId, deliveryType }
 */
export function createOrder(data) {
  return post('/orders', data).then(res => {
    if (res.data) {
      res.data = normalizeOrder(res.data)
    }
    return res
  })
}

/**
 * 获取订单列表
 */
export function getOrderList(params) {
  return get('/orders', params).then(res => {
    if (res.data && Array.isArray(res.data)) {
      res.data = res.data.map(normalizeOrder)
    }
    return res
  })
}

/**
 * 获取订单详情
 */
export function getOrderDetail(orderId) {
  return get(`/orders/${orderId}`).then(res => {
    if (res.data) {
      res.data = normalizeOrder(res.data)
    }
    return res
  })
}

/**
 * 取消订单
 */
export function cancelOrder(orderId) {
  return put(`/orders/${orderId}/status?status=CANCELLED`)
}
