/**
 * 认证相关接口
 * 对接后端 /api/auth/*
 */
import { get, post } from '@/utils/request'

/**
 * 学生登录 - 学号 + 密码
 * @param {string} studentId 学号（后端字段名是 username）
 * @param {string} password 密码
 */
export function login(studentId, password) {
  return post('/auth/login', { username: studentId, password })
}

/**
 * 微信登录（预留，后期对接）
 */
export function wxLogin(code) {
  return post('/auth/wx-login', { code })
}

/**
 * 获取当前用户信息
 */
export function getUserInfo() {
  return get('/auth/info')
}
