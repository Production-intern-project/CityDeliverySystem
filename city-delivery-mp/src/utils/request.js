/**
 * 统一请求封装 - 爽送小程序
 * 参照 admin/src/utils/request.js，使用 uni.request 替代 axios
 */

// #ifdef H5
const BASE_URL = '/api'
// #endif
// #ifndef H5
const BASE_URL = 'http://localhost:8080/api'
// #endif

const TOKEN_KEY = 'token'

/**
 * 基础请求方法
 */
function request(options) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync(TOKEN_KEY)

    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        ...options.header
      },
      timeout: options.timeout || 15000,
      success: (res) => {
        const data = res.data
        if (data.code === 200) {
          resolve(data)
        } else if (data.code === 401) {
          // token 过期，清除登录态并跳转登录
          uni.removeStorageSync(TOKEN_KEY)
          uni.removeStorageSync('userInfo')
          uni.reLaunch({ url: '/pages/login/login' })
          reject(new Error(data.message || '登录已过期'))
        } else {
          uni.showToast({
            title: data.message || '请求失败',
            icon: 'none',
            duration: 2000
          })
          reject(new Error(data.message || '请求失败'))
        }
      },
      fail: (err) => {
        uni.showToast({
          title: '网络连接失败',
          icon: 'none',
          duration: 2000
        })
        reject(err)
      }
    })
  })
}

export function get(url, data, options = {}) {
  return request({ url, method: 'GET', data, ...options })
}

export function post(url, data, options = {}) {
  return request({ url, method: 'POST', data, ...options })
}

export function put(url, data, options = {}) {
  return request({ url, method: 'PUT', data, ...options })
}

export function del(url, data, options = {}) {
  return request({ url, method: 'DELETE', data, ...options })
}

export default request
