/**
 * 用户状态管理 - 城市配送版本
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '@/api/auth'
import { getBuildingList, getWarehouseList } from '@/api/address'

const TOKEN_KEY = 'token'
const USER_KEY = 'userInfo'

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync(TOKEN_KEY) || '')
  const userInfo = ref(JSON.parse(uni.getStorageSync(USER_KEY) || 'null'))
  const buildings = ref([])
  const warehouses = ref([])
  const selectedBuilding = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const currentBuildingName = computed(() => {
    return selectedBuilding.value ? selectedBuilding.value.name : '选择地址'
  })

  async function login(username, password) {
    try {
      const res = await loginApi(username, password)
      token.value = res.data.token
      userInfo.value = {
        userId: res.data.userId,
        username: res.data.username,
        role: res.data.role,
        avatarUrl: res.data.avatarUrl,
      }
      uni.setStorageSync(TOKEN_KEY, res.data.token)
      uni.setStorageSync(USER_KEY, JSON.stringify(userInfo.value))
      return res
    } catch (e) {
      throw e
    }
  }

  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      uni.setStorageSync(USER_KEY, JSON.stringify(res.data))
      return res
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    selectedBuilding.value = null
    uni.removeStorageSync(TOKEN_KEY)
    uni.removeStorageSync(USER_KEY)
    uni.reLaunch({ url: '/pages/login/login' })
  }

  async function fetchBuildings() {
    try {
      const [buildingRes, warehouseRes] = await Promise.all([
        getBuildingList(),
        getWarehouseList()
      ])
      buildings.value = buildingRes.data || []
      warehouses.value = warehouseRes.data || []
      return { buildings: buildings.value, warehouses: warehouses.value }
    } catch (e) {
      console.error('获取建筑列表失败', e)
    }
  }

  function selectBuilding(building) {
    selectedBuilding.value = building
    uni.setStorageSync('selectedBuilding', JSON.stringify(building))
  }

  function restoreBuilding() {
    const saved = uni.getStorageSync('selectedBuilding')
    if (saved) {
      try {
        selectedBuilding.value = JSON.parse(saved)
      } catch (e) {
        selectedBuilding.value = null
      }
    }
  }

  restoreBuilding()

  return {
    token,
    userInfo,
    buildings,
    warehouses,
    selectedBuilding,
    isLoggedIn,
    currentBuildingName,
    login,
    fetchUserInfo,
    logout,
    fetchBuildings,
    selectBuilding
  }
})
