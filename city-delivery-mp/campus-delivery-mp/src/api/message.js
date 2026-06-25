/**
 * 消息相关接口
 * 对接后端 /api/messages/*
 */
import { get } from '@/utils/request'

/**
 * 获取消息列表（分页）
 * @param {Object} params - { type, page, size }
 */
export function getMessageList(params = {}) {
  return get('/messages', params)
}

/**
 * 获取未读消息数量
 */
export function getUnreadCount() {
  return get('/messages/unread-count')
}

/**
 * 获取消息详情
 * @param {number} messageId
 */
export function getMessageDetail(messageId) {
  return get(`/messages/${messageId}`)
}
