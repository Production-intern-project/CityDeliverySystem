/**
 * 购物车状态管理
 * 按商家维度存储，key = shopId
 * 每个商品项: { dishId, name, image, price, quantity, specs, categoryId }
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const CART_KEY = 'cart'

/**
 * 从本地存储恢复购物车
 */
function loadCart() {
  try {
    return JSON.parse(uni.getStorageSync(CART_KEY) || '{}')
  } catch {
    return {}
  }
}

/**
 * 持久化购物车到本地
 */
function saveCart(cartMap) {
  uni.setStorageSync(CART_KEY, JSON.stringify(cartMap))
}

export const useCartStore = defineStore('cart', () => {
  // shopId -> { shopName, shopImage, items: Map<dishId+specsKey, CartItem> }
  const cartMap = ref(loadCart())

  // ---- getters ----

  /**
   * 当前选中的商家ID（只有一个商家有商品时有效）
   */
  const currentShopId = computed(() => {
    const keys = Object.keys(cartMap.value)
    return keys.length === 1 ? keys[0] : null
  })

  /**
   * 当前商家下的购物车条目数组
   */
  const currentItems = computed(() => {
    if (!currentShopId.value) return []
    return Object.values(cartMap.value[currentShopId.value]?.items || {})
  })

  /**
   * 当前商家总数量
   */
  const currentCount = computed(() => {
    return currentItems.value.reduce((sum, item) => sum + item.quantity, 0)
  })

  /**
   * 当前商家总金额（分）
   */
  const currentTotal = computed(() => {
    return currentItems.value.reduce((sum, item) => {
      return sum + item.price * item.quantity
    }, 0)
  })

  /**
   * 全局购物车角标总数
   */
  const totalCount = computed(() => {
    let total = 0
    for (const shopData of Object.values(cartMap.value)) {
      for (const item of Object.values(shopData.items || {})) {
        total += item.quantity
      }
    }
    return total
  })

  /**
   * 获取某个商品在当前商家的数量
   */
  function getItemQuantity(shopId, dishId, specsKey = '') {
    const key = `${dishId}_${specsKey}`
    return cartMap.value[shopId]?.items?.[key]?.quantity || 0
  }

  // ---- actions ----

  /**
   * 添加商品到购物车
   */
  function addItem(shopId, shopName, shopImage, item) {
    if (!cartMap.value[shopId]) {
      // 如果已有其他商家的商品，清空（爽提逻辑：一次只能点一家）
      cartMap.value = {}
      cartMap.value[shopId] = { shopName, shopImage, items: {} }
    }

    const specsKey = (item.specs || []).join('-')
    const key = `${item.dishId}_${specsKey}`
    const cart = cartMap.value[shopId]

    if (cart.items[key]) {
      cart.items[key].quantity += 1
    } else {
      cart.items[key] = {
        dishId: item.dishId,
        name: item.name,
        image: item.image,
        price: item.price,
        quantity: 1,
        specs: item.specs || [],
        specsKey,
        categoryId: item.categoryId
      }
    }

    saveCart(cartMap.value)
  }

  /**
   * 减少商品数量
   */
  function reduceItem(shopId, dishId, specsKey = '') {
    const key = `${dishId}_${specsKey}`
    const cart = cartMap.value[shopId]
    if (!cart?.items?.[key]) return

    cart.items[key].quantity -= 1
    if (cart.items[key].quantity <= 0) {
      delete cart.items[key]
      // 商家无商品则移除
      if (Object.keys(cart.items).length === 0) {
        delete cartMap.value[shopId]
      }
    }

    saveCart(cartMap.value)
  }

  /**
   * 清空指定商家购物车
   */
  function clearShop(shopId) {
    delete cartMap.value[shopId]
    saveCart(cartMap.value)
  }

  /**
   * 清空全部购物车
   */
  function clearAll() {
    cartMap.value = {}
    saveCart(cartMap.value)
  }

  /**
   * 结算后清空购物车
   */
  function checkout(shopId) {
    delete cartMap.value[shopId]
    saveCart(cartMap.value)
  }

  return {
    cartMap,
    currentShopId,
    currentItems,
    currentCount,
    currentTotal,
    totalCount,
    getItemQuantity,
    addItem,
    reduceItem,
    clearShop,
    clearAll,
    checkout
  }
})
