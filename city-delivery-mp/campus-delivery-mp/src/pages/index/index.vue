<template>
  <view class="index-page">
    <view class="top-header">
      <view class="header-bg"></view>
      <view class="header-content">
        <view class="brand">
          <text class="brand-icon">🚚</text>
          <text class="brand-name">城市配送</text>
        </view>
        <view class="greeting">
          <text class="greeting-text">您好，{{ userStore.userInfo?.username || '用户' }}</text>
          <text class="greeting-sub">智能配送，高效直达</text>
        </view>
      </view>
    </view>

    <view class="main-content">
      <view class="delivery-card">
        <view class="card-header">
          <text class="card-title">📦 新建配送订单</text>
        </view>
        
        <view class="form-section">
          <view class="section-title">配送方式</view>
          <view class="delivery-types">
            <view 
              v-for="type in deliveryTypes" 
              :key="type.value"
              class="type-item"
              :class="{ active: deliveryType === type.value }"
              @tap="deliveryType = type.value"
            >
              <text class="type-icon">{{ type.icon }}</text>
              <text class="type-name">{{ type.name }}</text>
            </view>
          </view>
        </view>

        <view class="form-section">
          <view class="section-title">发货仓库</view>
          <view 
            class="select-box"
            @tap="showWarehousePicker = true"
          >
            <text v-if="userStore.selectedWarehouse" class="select-value">
              {{ userStore.selectedWarehouse.name }}
            </text>
            <text v-else class="select-placeholder">请选择仓库</text>
            <uni-icons type="right" size="20" color="#999" />
          </view>
        </view>

        <view class="form-section">
          <view class="section-title">配送目的地</view>
          <view 
            class="select-box"
            @tap="showBuildingPicker = true"
          >
            <text v-if="userStore.selectedTarget" class="select-value">
              {{ userStore.selectedTarget.name }}
            </text>
            <text v-else class="select-placeholder">请选择目的地</text>
            <uni-icons type="right" size="20" color="#999" />
          </view>
        </view>

        <view class="form-section">
          <view class="section-title">货物信息</view>
          <view class="goods-input">
            <input 
              v-model="goodsName" 
              placeholder="请输入货物名称" 
              class="input-field"
            />
            <input 
              v-model="goodsWeight" 
              placeholder="重量(kg)" 
              class="input-field"
              type="digit"
            />
          </view>
        </view>

        <view class="submit-btn" @tap="submitOrder">
          <text class="btn-text">提交订单</text>
        </view>
      </view>

      <view class="status-card">
        <view class="card-header">
          <text class="card-title">📊 配送状态</text>
        </view>
        <view class="status-list">
          <view class="status-item" v-for="(stat, idx) in statusStats" :key="idx">
            <text class="status-num">{{ stat.count }}</text>
            <text class="status-label">{{ stat.label }}</text>
          </view>
        </view>
      </view>

      <view class="orders-card">
        <view class="card-header">
          <text class="card-title">🚀 进行中的订单</text>
          <text class="card-more" @tap="goOrders">查看全部</text>
        </view>
        <view class="orders-list">
          <view 
            v-for="order in recentOrders" 
            :key="order.id" 
            class="order-item"
            @tap="goOrderDetail(order.id)"
          >
            <view class="order-icon">
              <text>{{ getDeliveryIcon(order.deliveryType) }}</text>
            </view>
            <view class="order-info">
              <text class="order-no">订单号: {{ order.orderNo }}</text>
              <text class="order-desc">{{ getOrderDesc(order) }}</text>
            </view>
            <view class="order-status" :class="order.status.toLowerCase()">
              {{ getStatusText(order.status) }}
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="showWarehousePicker" class="picker-mask" @tap="showWarehousePicker = false">
      <view class="picker-content" @tap.stop>
        <view class="picker-header">
          <text class="picker-title">选择发货仓库</text>
          <text class="picker-close" @tap="showWarehousePicker = false">✕</text>
        </view>
        <scroll-view class="picker-list" scroll-y>
          <view 
            v-for="wh in userStore.warehouses" 
            :key="wh.id"
            class="picker-item"
            :class="{ active: userStore.selectedWarehouse?.id === wh.id }"
            @tap="selectWarehouse(wh)"
          >
            <text class="picker-item-name">{{ wh.name }}</text>
            <uni-icons v-if="userStore.selectedWarehouse?.id === wh.id" type="checkmarkempty" size="20" color="#1677ff" />
          </view>
          <view v-if="userStore.warehouses.length === 0" class="picker-empty">
            <text>暂无仓库数据</text>
          </view>
        </scroll-view>
      </view>
    </view>

    <view v-if="showBuildingPicker" class="picker-mask" @tap="showBuildingPicker = false">
      <view class="picker-content" @tap.stop>
        <view class="picker-header">
          <text class="picker-title">选择配送目的地</text>
          <text class="picker-close" @tap="showBuildingPicker = false">✕</text>
        </view>
        <scroll-view class="picker-list" scroll-y>
          <view 
            v-for="building in userStore.buildings" 
            :key="building.id"
            class="picker-item"
            :class="{ active: userStore.selectedTarget?.id === building.id }"
            @tap="selectTarget(building)"
          >
            <text class="picker-item-name">{{ building.name }}</text>
            <text class="picker-item-type">{{ getBuildingTypeName(building.type) }}</text>
            <uni-icons v-if="userStore.selectedTarget?.id === building.id" type="checkmarkempty" size="20" color="#1677ff" />
          </view>
          <view v-if="userStore.buildings.length === 0" class="picker-empty">
            <text>暂无建筑数据</text>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store'
import { createOrder, getOrderList } from '@/api/order'

const userStore = useUserStore()

const deliveryType = ref('AGV')
const goodsName = ref('')
const goodsWeight = ref('')
const showWarehousePicker = ref(false)
const showBuildingPicker = ref(false)
const recentOrders = ref([])
const statusStats = ref([
  { count: 0, label: '待配送' },
  { count: 0, label: '配送中' },
  { count: 0, label: '已完成' }
])

const deliveryTypes = [
  { value: 'AGV', name: '地面AGV', icon: '🤖' },
  { value: 'UAV', name: '无人机', icon: '✈️' }
]

onShow(() => {
  if (userStore.buildings.length === 0) {
    userStore.fetchBuildings()
  }
  fetchOrders()
})

function fetchOrders() {
  getOrderList().then(res => {
    const orders = res.data || []
    recentOrders.value = orders.filter(o => ['PENDING', 'DISPATCHED', 'DELIVERING'].includes(o.status)).slice(0, 3)
    
    statusStats.value[0].count = orders.filter(o => o.status === 'PENDING').length
    statusStats.value[1].count = orders.filter(o => ['DISPATCHED', 'DELIVERING'].includes(o.status)).length
    statusStats.value[2].count = orders.filter(o => o.status === 'COMPLETED').length
  }).catch(() => {})
}

function selectWarehouse(wh) {
  userStore.selectWarehouse(wh)
  showWarehousePicker.value = false
}

function selectTarget(building) {
  userStore.selectTarget(building)
  showBuildingPicker.value = false
}

function getDeliveryIcon(type) {
  return type === 'UAV' ? '✈️' : '🤖'
}

function getBuildingTypeName(type) {
  const types = { warehouse: '仓库', commercial: '商业楼', residential: '住宅楼', teaching: '教学楼', library: '图书馆', cafeteria: '食堂' }
  return types[type] || '其他'
}

function getStatusText(status) {
  const texts = { PENDING: '待配送', PREPARING: '准备中', DISPATCHED: '已分派', DELIVERING: '配送中', COMPLETED: '已完成', CANCELLED: '已取消' }
  return texts[status] || status
}

function getOrderDesc(order) {
  return `${order.warehouseName || '仓库'} → ${order.destinationName || '目的地'}`
}

function submitOrder() {
  if (!userStore.selectedWarehouse) {
    uni.showToast({ title: '请选择发货仓库', icon: 'none' })
    return
  }
  if (!userStore.selectedTarget) {
    uni.showToast({ title: '请选择配送目的地', icon: 'none' })
    return
  }
  if (!goodsName.value.trim()) {
    uni.showToast({ title: '请输入货物名称', icon: 'none' })
    return
  }

  const orderData = {
    warehouseId: userStore.selectedWarehouse.id,
    sourceBuildingId: userStore.selectedWarehouse.id,
    targetBuildingId: userStore.selectedTarget.id,
    deliveryType: deliveryType.value
  }

  createOrder(orderData).then(() => {
    uni.showToast({ title: '订单提交成功', icon: 'success' })
    goodsName.value = ''
    goodsWeight.value = ''
    fetchOrders()
  }).catch(e => {
    uni.showToast({ title: e.message || '提交失败', icon: 'none' })
  })
}

function goOrders() {
  uni.switchTab({ url: '/pages/order/list' })
}

function goOrderDetail(orderId) {
  uni.navigateTo({ url: `/pages/order/detail?id=${orderId}` })
}
</script>

<style lang="scss" scoped>
page {
  background: #f0f2f5;
}

.index-page {
  min-height: 100vh;
  padding-bottom: calc(env(safe-area-inset-bottom) + 120rpx);
}

.top-header {
  position: relative;
  height: 300rpx;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%);
}

.header-content {
  position: relative;
  z-index: 1;
  padding: 60rpx 30rpx 30rpx;
}

.brand {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.brand-icon {
  font-size: 48rpx;
  margin-right: 12rpx;
}

.brand-name {
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
}

.greeting {
  display: flex;
  flex-direction: column;
}

.greeting-text {
  font-size: 32rpx;
  color: rgba(255, 255, 255, 0.95);
  margin-bottom: 6rpx;
}

.greeting-sub {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

.main-content {
  padding: 0 30rpx;
  margin-top: -40rpx;
  position: relative;
  z-index: 2;
}

.delivery-card, .status-card, .orders-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.card-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.card-more {
  font-size: 26rpx;
  color: #1677ff;
}

.form-section {
  margin-bottom: 28rpx;
}

.section-title {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.delivery-types {
  display: flex;
  gap: 20rpx;
}

.type-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 0;
  border-radius: 16rpx;
  background: #f5f5f5;
  border: 2rpx solid transparent;
  transition: all 0.3s;
}

.type-item.active {
  background: #e6f0ff;
  border-color: #1677ff;
}

.type-icon {
  font-size: 48rpx;
  margin-bottom: 12rpx;
}

.type-name {
  font-size: 26rpx;
  color: #333;
}

.select-box {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
}

.select-value {
  font-size: 30rpx;
  color: #333;
}

.select-placeholder {
  font-size: 30rpx;
  color: #999;
}

.goods-input {
  display: flex;
  gap: 16rpx;
}

.input-field {
  flex: 1;
  padding: 24rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
  font-size: 28rpx;
}

.submit-btn {
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%);
  border-radius: 50rpx;
  padding: 28rpx 0;
  margin-top: 16rpx;
}

.btn-text {
  display: block;
  text-align: center;
  font-size: 32rpx;
  font-weight: bold;
  color: #fff;
}

.status-list {
  display: flex;
  justify-content: space-around;
}

.status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.status-num {
  font-size: 48rpx;
  font-weight: bold;
  color: #1677ff;
}

.status-label {
  font-size: 24rpx;
  color: #666;
  margin-top: 8rpx;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.order-item {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: #f9f9f9;
  border-radius: 12rpx;
}

.order-icon {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 12rpx;
  font-size: 40rpx;
  margin-right: 20rpx;
}

.order-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.order-no {
  font-size: 26rpx;
  color: #999;
  margin-bottom: 6rpx;
}

.order-desc {
  font-size: 28rpx;
  color: #333;
}

.order-status {
  font-size: 24rpx;
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  background: #f0f0f0;
  color: #666;
}

.order-status.pending {
  background: #fff7e6;
  color: #fa8c16;
}

.order-status.dispatched {
  background: #e6f7ff;
  color: #1890ff;
}

.order-status.delivering {
  background: #f6ffed;
  color: #52c41a;
}

.picker-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
}

.picker-content {
  width: 100%;
  background: #fff;
  border-radius: 30rpx 30rpx 0 0;
  max-height: 70vh;
}

.picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx;
  border-bottom: 1rpx solid #eee;
}

.picker-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.picker-close {
  font-size: 36rpx;
  color: #999;
  padding: 10rpx;
}

.picker-list {
  max-height: 60vh;
}

.picker-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.picker-item.active {
  background: #f0f5ff;
}

.picker-item-name {
  font-size: 30rpx;
  color: #333;
  margin-right: 16rpx;
}

.picker-item-type {
  font-size: 24rpx;
  color: #999;
  flex: 1;
}

.picker-empty {
  padding: 60rpx;
  text-align: center;
  font-size: 28rpx;
  color: #999;
}
</style>
