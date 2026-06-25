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
  const selectedWarehouse = ref(null)
  const selectedTarget = ref(null)

  const isLoggedIn = computed(() => !!token.value)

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
      throw e
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    selectedWarehouse.value = null
    selectedTarget.value = null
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
      buildings.value = buildingRes.data.records || buildingRes.data.list || buildingRes.data || []
      warehouses.value = warehouseRes.data || []
      return { buildings: buildings.value, warehouses: warehouses.value }
    } catch (e) {
      console.error('获取建筑列表失败', e)
    }
  }

  function selectWarehouse(warehouse) {
    selectedWarehouse.value = warehouse
    uni.setStorageSync('selectedWarehouse', JSON.stringify(warehouse))
  }

  function selectTarget(building) {
    selectedTarget.value = building
    uni.setStorageSync('selectedTarget', JSON.stringify(building))
  }

  function restoreSelections() {
    const savedWarehouse = uni.getStorageSync('selectedWarehouse')
    if (savedWarehouse) {
      try {
        selectedWarehouse.value = JSON.parse(savedWarehouse)
      } catch (e) {
        selectedWarehouse.value = null
      }
    }
    const savedTarget = uni.getStorageSync('selectedTarget')
    if (savedTarget) {
      try {
        selectedTarget.value = JSON.parse(savedTarget)
      } catch (e) {
        selectedTarget.value = null
      }
    }
  }

  restoreSelections()

  return {
    token,
    userInfo,
    buildings,
    warehouses,
    selectedWarehouse,
    selectedTarget,
    isLoggedIn,
    login,
    fetchUserInfo,
    logout,
    fetchBuildings,
    selectWarehouse,
    selectTarget
  }
})
