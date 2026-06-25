<template>
  <view class="cart-page">
    <view class="page-title">
      <text class="title-text">确认订单</text>
    </view>

    <!-- 配送地址 -->
    <view class="address-card" @tap="goAddress">
      <view v-if="selectedAddress" class="address-info">
        <view class="address-row">
          <text class="contact-name">{{ selectedAddress.contactName }}</text>
          <text class="contact-phone">{{ selectedAddress.contactPhone }}</text>
        </view>
        <text class="address-detail">{{ selectedAddress.building }} {{ selectedAddress.floor }} {{ selectedAddress.room }}</text>
        <uni-icons type="right" size="16" color="#999" />
      </view>
      <view v-else class="address-empty">
        <uni-icons type="location" size="20" color="#ec664c" />
        <text>请选择配送地址</text>
        <uni-icons type="right" size="16" color="#999" />
      </view>
    </view>

    <!-- 商品列表 -->
    <view class="shop-info-bar">
      <image class="shop-icon" :src="shopInfo.shopImage" mode="aspectFill" />
      <text class="shop-name">{{ shopInfo.shopName }}</text>
    </view>

    <view class="goods-list">
      <view v-for="item in cartItems" :key="item.dishId" class="goods-item">
        <image class="goods-img" :src="item.image" mode="aspectFill" />
        <view class="goods-info">
          <text class="goods-name">{{ item.name }}</text>
          <text class="goods-specs" v-if="item.specs && item.specs.length">{{ item.specs.join(', ') }}</text>
          <view class="goods-bottom">
            <text class="goods-price">¥{{ (item.price / 100).toFixed(2) }}</text>
            <text class="goods-qty">x{{ item.quantity }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 备注 -->
    <view class="remark-bar">
      <text class="remark-label">备注</text>
      <input class="remark-input" v-model="remark" placeholder="选填，如忌口、偏好等" maxlength="100" />
    </view>

    <!-- 价格明细 -->
    <view class="price-summary">
      <view class="price-row">
        <text class="price-label">商品小计</text>
        <text class="price-value">¥{{ subtotal }}</text>
      </view>
      <view class="price-row" v-if="deliveryFee > 0">
        <text class="price-label">配送费</text>
        <text class="price-value">¥{{ (deliveryFee / 100).toFixed(2) }}</text>
      </view>
    </view>

    <!-- 底部提交栏 -->
    <view class="submit-bar">
      <view class="submit-inner">
        <view class="total-area">
          <text class="total-label">合计</text>
          <text class="total-price">¥{{ totalPrice }}</text>
        </view>
        <view class="btn-submit" @tap="handleSubmit">提交订单</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useCartStore, useUserStore } from '@/store'
import { createOrder } from '@/api/order'
import { getAddressList } from '@/api/address'
import { getShopDetail } from '@/api/shop'

const cartStore = useCartStore()
const userStore = useUserStore()

const shopId = ref(null)
const shopInfo = ref({})
const addresses = ref([])
const selectedAddress = ref(null)
const remark = ref('')

const cartItems = computed(() => cartStore.currentItems)

const subtotal = computed(() => {
  return (cartStore.currentTotal / 100).toFixed(2)
})

const deliveryFee = computed(() => {
  return shopInfo.value.deliveryFee || 0
})

const totalPrice = computed(() => {
  const goods = cartStore.currentTotal / 100
  const fee = deliveryFee.value / 100
  return (goods + fee).toFixed(2)
})

onLoad((options) => {
  shopId.value = parseInt(options.shopId)
  fetchShopAndAddress()

  // 监听地址选择页通过 eventChannel 回传的地址
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const channel = currentPage.getOpenerEventChannel?.()
  if (channel && channel.on) {
    channel.on('selectAddress', (addr) => {
      selectedAddress.value = addr
    })
  }
})

async function fetchShopAndAddress() {
  try {
    const [shopRes, addrRes] = await Promise.all([
      getShopDetail(shopId.value),
      getAddressList()
    ])
    shopInfo.value = shopRes.data || {}
    addresses.value = addrRes.data || []
    // 自动选中默认地址
    const defaultAddr = addresses.value.find(a => a.isDefault)
    selectedAddress.value = defaultAddr || addresses.value[0] || null
  } catch (e) {
    console.error('获取信息失败', e)
  }
}

function goAddress() {
  uni.navigateTo({ url: '/pages/address/list?mode=select' })
}

async function handleSubmit() {
  if (!selectedAddress.value) {
    uni.showToast({ title: '请选择配送地址', icon: 'none' })
    return
  }
  if (cartItems.value.length === 0) {
    uni.showToast({ title: '购物车为空', icon: 'none' })
    return
  }

  try {
    // 拼接完整地址字符串
    const addr = selectedAddress.value
    const deliveryAddress = `${addr.building || ''} ${addr.floor || ''} ${addr.room || ''}`.trim()

    const orderData = {
      // 后端字段是 cafeteriaId（食堂ID），前端语义上的 shopId 实际就是 cafeteriaId
      cafeteriaId: shopId.value,
      deliveryAddress,
      receiverName: addr.contactName,
      receiverPhone: addr.contactPhone,
      remark: remark.value,
      paymentMethod: 'MOCK',
      items: cartItems.value.map(item => ({
        dishId: item.dishId,
        quantity: item.quantity
      }))
    }

    const res = await createOrder(orderData)
    // 下单成功，清空购物车
    cartStore.checkout(shopId.value)
    uni.showToast({ title: '下单成功', icon: 'success' })

    // 跳转订单详情
    setTimeout(() => {
      uni.redirectTo({
        url: `/pages/order/detail?id=${res.data.id || res.data.orderId}`
      })
    }, 500)
  } catch (e) {
    console.error('下单失败', e)
  }
}
</script>

<style lang="scss" scoped>
.cart-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: calc(env(safe-area-inset-bottom) + 140rpx);
}

.page-title {
  padding: 24rpx 30rpx;
  background: #fff;
}

.title-text {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
}

/* 地址卡片 */
.address-card {
  background: #fff;
  border-radius: 12rpx;
  margin: 16rpx 24rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
}

.address-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.address-row {
  display: flex;
  align-items: center;
  margin-bottom: 8rpx;
}

.contact-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-right: 20rpx;
}

.contact-phone {
  font-size: 28rpx;
  color: #666;
}

.address-detail {
  font-size: 26rpx;
  color: #666;
}

.address-empty {
  flex: 1;
  display: flex;
  align-items: center;
  font-size: 28rpx;
  color: #ec664c;
}

/* 商家信息栏 */
.shop-info-bar {
  background: #fff;
  border-radius: 12rpx;
  margin: 0 24rpx 16rpx;
  padding: 20rpx 24rpx;
  display: flex;
  align-items: center;
}

.shop-icon {
  width: 48rpx;
  height: 48rpx;
  border-radius: 8rpx;
  margin-right: 12rpx;
}

.shop-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

/* 商品列表 */
.goods-list {
  background: #fff;
  border-radius: 12rpx;
  margin: 0 24rpx 16rpx;
  padding: 16rpx 24rpx;
}

.goods-item {
  display: flex;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f9f9f9;

  &:last-child {
    border-bottom: none;
  }
}

.goods-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  overflow: hidden;
}

.goods-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}

.goods-specs {
  font-size: 22rpx;
  color: #999;
  margin-top: 4rpx;
}

.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}

.goods-price {
  color: #ec664c;
  font-size: 28rpx;
}

.goods-qty {
  color: #999;
  font-size: 24rpx;
}

/* 备注 */
.remark-bar {
  background: #fff;
  border-radius: 12rpx;
  margin: 0 24rpx 16rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
}

.remark-label {
  font-size: 28rpx;
  color: #333;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.remark-input {
  flex: 1;
  font-size: 26rpx;
  color: #333;
}

/* 价格明细 */
.price-summary {
  background: #fff;
  border-radius: 12rpx;
  margin: 0 24rpx 16rpx;
  padding: 24rpx;
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: 8rpx 0;
}

.price-label {
  font-size: 26rpx;
  color: #666;
}

.price-value {
  font-size: 26rpx;
  color: #333;
}

/* 底部提交栏 */
.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding-bottom: env(safe-area-inset-bottom);
  border-top: 1rpx solid #eee;
  z-index: 100;
}

.submit-inner {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
}

.total-area {
  flex: 1;
  display: flex;
  align-items: baseline;
}

.total-label {
  font-size: 26rpx;
  color: #333;
  margin-right: 8rpx;
}

.total-price {
  font-size: 40rpx;
  font-weight: 700;
  color: #ec664c;
}

.btn-submit {
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  border-radius: 40rpx;
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  width: 240rpx;
}
</style>
