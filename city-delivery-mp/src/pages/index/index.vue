<template>
  <view class="delivery-page">
    <view class="header">
      <view class="header-content">
        <text class="title">城市智能配送</text>
        <text class="subtitle">即时配送 · 极速到达</text>
      </view>
      <view class="header-bg"></view>
    </view>

    <view class="content">
      <view class="section">
        <view class="section-header">
          <text class="section-title">配送方式</text>
        </view>
        <view class="delivery-types">
          <view
            class="type-item"
            :class="{ active: deliveryType === 'AGV' }"
            @tap="deliveryType = 'AGV'"
          >
            <view class="type-icon-box" :class="{ active: deliveryType === 'AGV' }">
              <image class="type-icon" src="/static/images/icon_deliver.png" mode="aspectFit" />
            </view>
            <text class="type-name">地面配送</text>
            <text class="type-desc">AGV机器人 · 精准高效</text>
          </view>
          <view
            class="type-item"
            :class="{ active: deliveryType === 'UAV' }"
            @tap="deliveryType = 'UAV'"
          >
            <view class="type-icon-box" :class="{ active: deliveryType === 'UAV' }">
              <image class="type-icon" src="/static/images/icon_drone.png" mode="aspectFit" />
            </view>
            <text class="type-name">无人机配送</text>
            <text class="type-desc">空中直达 · 快速便捷</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">选择仓库</text>
          <text class="section-sub">{{ selectedWarehouse?.name || '请选择' }}</text>
        </view>
        <scroll-view scroll-y class="building-scroll">
          <view
            v-for="wh in warehouses"
            :key="wh.id"
            class="building-item"
            :class="{ selected: selectedWarehouse?.id === wh.id }"
            @tap="selectedWarehouse = wh"
          >
            <view class="building-icon warehouse">仓</view>
            <view class="building-info">
              <text class="building-name">{{ wh.name }}</text>
              <text class="building-type">{{ wh.type }}</text>
            </view>
            <view v-if="selectedWarehouse?.id === wh.id" class="check-icon">
              <uni-icons type="checkmarkempty" size="20" color="#4a90e2" />
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">选择目的地</text>
          <text class="section-sub">{{ selectedTarget?.name || '请选择' }}</text>
        </view>
        <scroll-view scroll-y class="building-scroll">
          <view
            v-for="b in buildings"
            :key="b.id"
            class="building-item"
            :class="{ selected: selectedTarget?.id === b.id }"
            @tap="selectedTarget = b"
          >
            <view class="building-icon" :style="{ background: b.color || '#4a7bc0' }">
              {{ b.name.charAt(0) }}
            </view>
            <view class="building-info">
              <text class="building-name">{{ b.name }}</text>
              <text class="building-type">{{ b.type }}</text>
            </view>
            <view v-if="selectedTarget?.id === b.id" class="check-icon">
              <uni-icons type="checkmarkempty" size="20" color="#4a90e2" />
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="section" v-if="activeOrders.length > 0">
        <view class="section-header">
          <text class="section-title">进行中的订单</text>
          <text class="section-badge">{{ activeOrders.length }}</text>
        </view>
        <view class="order-list">
          <view
            v-for="order in activeOrders"
            :key="order.id"
            class="order-item"
            :class="order.status.toLowerCase()"
            @tap="goToDetail(order)"
          >
            <view class="order-header">
              <text class="order-no">{{ order.orderNo }}</text>
              <text class="order-status" :class="order.status.toLowerCase()">
                {{ statusText(order.status) }}
              </text>
            </view>
            <view class="order-route">
              {{ getBuildingName(order.sourceBuildingId) }} → {{ getBuildingName(order.targetBuildingId) }}
            </view>
            <view class="order-footer">
              <text class="order-time">{{ formatTime(order.createTime) }}</text>
              <text class="order-type">{{ order.deliveryType === 'AGV' ? '地面配送' : '无人机配送' }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </view>

    <view class="action-bar">
      <button
        class="btn-create"
        :class="{ disabled: !selectedWarehouse || !selectedTarget }"
        :disabled="!selectedWarehouse || !selectedTarget"
        @tap="createOrder"
      >
        <text class="btn-text">立即下单</text>
        <text class="btn-arrow">→</text>
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { createOrder as createOrderApi, getOrderList } from '@/api/order'

const userStore = useUserStore()

const deliveryType = ref('AGV')
const warehouses = ref([])
const buildings = ref([])
const selectedWarehouse = ref(null)
const selectedTarget = ref(null)
const activeOrders = ref([])

onShow(async () => {
  await loadData()
})

async function loadData() {
  try {
    const result = await userStore.fetchBuildings()
    warehouses.value = result?.warehouses || []
    buildings.value = result?.buildings || []
  } catch (e) {
    console.error('加载数据失败', e)
  }

  try {
    const res = await getOrderList()
    const orders = res.data || []
    activeOrders.value = orders.filter(o =>
      o.status === 'PENDING' || o.status === 'DELIVERING'
    )
  } catch (e) {
    console.error('加载订单失败', e)
  }
}

async function createOrder() {
  if (!selectedWarehouse.value || !selectedTarget.value) {
    uni.showToast({ title: '请选择仓库和目的地', icon: 'none' })
    return
  }

  try {
    await createOrderApi({
      sourceBuildingId: selectedWarehouse.value.id,
      targetBuildingId: selectedTarget.value.id,
      warehouseId: selectedWarehouse.value.id,
      deliveryType: deliveryType.value
    })
    uni.showToast({ title: '下单成功', icon: 'success' })
    selectedWarehouse.value = null
    selectedTarget.value = null
    await loadData()
  } catch (e) {
    uni.showToast({ title: '下单失败', icon: 'none' })
  }
}

function getBuildingName(id) {
  const b = buildings.value.find(b => b.id === id) ||
            warehouses.value.find(w => w.id === id)
  return b?.name || '未知'
}

function statusText(status) {
  const map = {
    PENDING: '待取货',
    DELIVERING: '配送中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getMonth() + 1}/${d.getDate()} ${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`
}

function goToDetail(order) {
  uni.navigateTo({
    url: `/pages/order/detail?id=${order.id}`
  })
}
</script>

<style lang="scss">
.delivery-page {
  min-height: 100vh;
  background: #f5f5f5;
  position: relative;
}

.header {
  position: relative;
  padding: 60rpx 32rpx 40rpx;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

.header-content {
  position: relative;
  z-index: 1;
}

.title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8rpx;
}

.subtitle {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
}

.content {
  padding: 0 24rpx;
}

.section {
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 24rpx;
  border-bottom: 1px solid #f0f0f0;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.section-sub {
  font-size: 24rpx;
  color: #999;
}

.section-badge {
  background: #4a90e2;
  color: #fff;
  font-size: 20rpx;
  padding: 4rpx 12rpx;
  border-radius: 20rpx;
}

.delivery-types {
  display: flex;
  padding: 24rpx;
  gap: 20rpx;
}

.type-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 16rpx;
  border-radius: 16rpx;
  background: #f9f9f9;
  border: 2px solid transparent;
  transition: all 0.3s;

  &.active {
    border-color: #4a90e2;
    background: #f0f6ff;
  }
}

.type-icon-box {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
  transition: all 0.3s;

  &.active {
    background: linear-gradient(135deg, #4a90e2, #357abd);
  }
}

.type-icon {
  width: 56rpx;
  height: 56rpx;
}

.type-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 6rpx;
}

.type-desc {
  font-size: 22rpx;
  color: #999;
}

.building-scroll {
  max-height: 400rpx;
}

.building-item {
  display: flex;
  align-items: center;
  padding: 20rpx 24rpx;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;

  &:last-child {
    border-bottom: none;
  }

  &.selected {
    background: #f0f6ff;
  }
}

.building-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  background: #4a7bc0;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 600;
  margin-right: 16rpx;

  &.warehouse {
    background: linear-gradient(135deg, #e74c3c, #c0392b);
  }
}

.building-info {
  flex: 1;
}

.building-name {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 4rpx;
}

.building-type {
  font-size: 22rpx;
  color: #999;
}

.check-icon {
  width: 32rpx;
  height: 32rpx;
}

.order-list {
  padding: 16rpx 24rpx;
}

.order-item {
  background: #f9f9f9;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
  border-left: 4px solid #ccc;

  &.pending {
    border-left-color: #f39c12;
  }

  &.delivering {
    border-left-color: #27ae60;
  }
}

.order-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.order-no {
  font-size: 26rpx;
  font-weight: 600;
  color: #333;
}

.order-status {
  font-size: 24rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;

  &.pending {
    background: #fef5e7;
    color: #f39c12;
  }

  &.delivering {
    background: #e8f5e9;
    color: #27ae60;
  }

  &.completed {
    background: #e8f5e9;
    color: #27ae60;
  }

  &.cancelled {
    background: #fce4ec;
    color: #e74c3c;
  }
}

.order-route {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 8rpx;
}

.order-footer {
  display: flex;
  justify-content: space-between;
}

.order-time {
  font-size: 22rpx;
  color: #999;
}

.order-type {
  font-size: 22rpx;
  color: #4a90e2;
}

.bottom-space {
  height: 140rpx;
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 24rpx;
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.btn-create {
  width: 100%;
  height: 96rpx;
  background: linear-gradient(135deg, #4a90e2, #357abd);
  color: #fff;
  border: none;
  border-radius: 48rpx;
  font-size: 32rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 20rpx rgba(74, 144, 226, 0.3);

  &::after {
    border: none;
  }

  &.disabled {
    background: #ccc;
    box-shadow: none;
  }
}

.btn-text {
  margin-right: 8rpx;
}

.btn-arrow {
  font-size: 36rpx;
  font-weight: 300;
}
</style>