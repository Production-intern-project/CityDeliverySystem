import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, registerApi } from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  function setLogin(data) {
    token.value = data.token
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      role: data.role,
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  async function login(username, password) {
    const res = await loginApi({ username, password })
    setLogin(res.data)
    return res.data
  }

  async function register(username, password) {
    const res = await registerApi({ username, password })
    return res.data
  }

  return { token, userInfo, login, logout, setLogin }
})
