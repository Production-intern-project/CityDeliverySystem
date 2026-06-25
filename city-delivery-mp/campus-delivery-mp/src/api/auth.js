import { get, post } from '@/utils/request'

export function login(username, password) {
  return post('/auth/login', { username, password })
}

export function register(username, password) {
  return post('/auth/register', { username, password })
}

export function getUserInfo() {
  return get('/auth/info')
}
