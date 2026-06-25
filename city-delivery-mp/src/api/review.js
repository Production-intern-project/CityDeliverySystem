/**
 * 评价相关接口
 * 对接后端 /api/reviews/*
 */
import { get, post } from '@/utils/request'

/**
 * 提交评价
 * @param {Object} data - { orderId, score, content, images }
 */
export function createReview(data) {
  return post('/reviews', data)
}

/**
 * 获取商家评价列表
 * @param {number} shopId
 * @param {Object} params - { page, size }
 */
export function getShopReviews(shopId, params = {}) {
  return get(`/shops/${shopId}/reviews`, params)
}
