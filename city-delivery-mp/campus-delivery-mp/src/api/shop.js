/**
 * 商家/店铺相关接口
 * 对接后端 /api/shops/*
 */
import { get } from '@/utils/request'

/**
 * 获取商家列表（首页）
 * @param {Object} params - { campusId, categoryId, sort, page, size }
 */
export function getShopList(params) {
  return get('/shops', params)
}

/**
 * 获取商家详情
 * @param {number} shopId
 */
export function getShopDetail(shopId) {
  return get(`/shops/${shopId}`)
}

/**
 * 获取商家分类列表
 * @param {number} shopId
 */
export function getShopCategories(shopId) {
  return get(`/shops/${shopId}/categories`)
}

/**
 * 获取菜品列表
 * @param {number} shopId
 * @param {Object} params - { categoryId, page, size }
 */
export function getDishList(shopId, params = {}) {
  return get(`/shops/${shopId}/dishes`, params)
}

/**
 * 获取菜品详情
 * @param {number} dishId
 */
export function getDishDetail(dishId) {
  return get(`/dishes/${dishId}`)
}

/**
 * 获取商家分类（全局，用于首页分类导航）
 */
export function getCategoryList() {
  return get('/categories')
}

/**
 * 搜索商家或菜品
 * @param {string} keyword
 */
export function search(keyword) {
  return get('/search', { keyword })
}

/**
 * 获取商家评价列表
 * @param {number} shopId
 * @param {Object} params - { page, size }
 */
export function getShopReviews(shopId, params = {}) {
  return get(`/shops/${shopId}/reviews`, params)
}
