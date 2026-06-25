<template>
  <view class="order-page">
    <view class="tabs">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: activeTab === tab.key }"
        @tap="activeTab = tab.key"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <view v-if="tab.count > 0" class="tab-badge">{{ tab.count }}</view>
      </view>
    </view>

    <view class="order-list" v-if="filteredOrders.length > 0">
      <view
        v-for="order in filteredOrders"
        :key="order.id"
        class="order-card"
        @tap="goToDetail(order)"
      >
        <view class="card-header">
          <text class="order-no">{{ order.orderNo }}</text>
          <text class="order-status" :class="order.status.toLowerCase()">
            {{ statusText(order.status) }}
          </text>
        </view>

        <view class="card-route">
          <view class="route-point start">
            <view class="point-dot"></view>
            <text class="point-name">{{ getBuildingName(order.sourceBuildingId) }}</text>
          </view>
          <view class="route-line"></view>
          <view class="route-point end">
            <view class="point-dot"></view>
            <text class="point-name">{{ getBuildingName(order.targetBuildingId) }}</text>
          </view>
        </view>

        <view class="card-footer">
          <view class="footer-left">
            <text class="delivery-type">{{ order.deliveryType === 'AGV' ? '地面配送' : '无人机配送' }}</text>
            <text class="order-time">{{ formatTime(order.createTime) }}</text>
          </view>
          <view class="footer-right">
            <button
              v-if="order.status === 'PENDING'"
              class="btn-action cancel"
              @tap.stop="cancelOrder(order)"
            >
              取消订单
            </button>
            <text v-else-if="order.status === 'DELIVERING'" class="delivering-text">
              配送中...
            </text>
          </view>
        </view>
      </view>
    </view>

    <view class="empty-state" v-else>
      <image class="empty-img" src="/static/images/no_shops.png" mode="aspectFit" />
      <text class="empty-text">暂无{{ activeTab === 'all' ? '' : tabs.find(t => t.key === activeTab)?.label }}订单</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { getOrderList, cancelOrder as cancelOrderApi } from '@/api/order'

const userStore = useUserStore()

const orders = ref([])
const activeTab = ref('all')

const tabs = computed(() => [
  { key: 'all', label: '全部', count: orders.value.length },
  { key: 'pending', label: '待取货', count: orders.value.filter(o => o.status === 'PENDING').length },
  { key: 'delivering', label: '配送中', count: orders.value.filter(o => o.status === 'DELIVERING').length },
  { key: 'completed', label: '已完成', count: orders.value.filter(o => o.status === 'COMPLETED').length },
  { key: 'cancelled', label: '已取消', count: orders.value.filter(o => o.status === 'CANCELLED').length }
])

const filteredOrders = computed(() => {
  if (activeTab.value === 'all') return orders.value
  return orders.value.filter(o => o.status === activeTab.value.toUpperCase())
})

onShow(async () => {
  await loadOrders()
})

async function loadOrders() {
  try {
    const res = await getOrderList()
    orders.value = res.data || []
  } catch (e) {
    console.error('加载订单失败', e)
  }
}

function getBuildingName(id) {
  const b = userStore.buildings.find(b => b.id === id) ||
            userStore.warehouses.find(w => w.id === id)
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

async function cancelOrder(order) {
  uni.showModal({
    title: '确认取消',
    content: '确定要取消这个订单吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await cancelOrderApi(order.id)
          uni.showToast({ title: '取消成功', icon: 'success' })
          await loadOrders()
        } catch (e) {
          uni.showToast({ title: '取消失败', icon: 'none' })
        }
      }
    }
  })
}
</script>

<style lang="scss">
.order-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 0 16rpx;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 10;
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  position: relative;

  &.active {
    .tab-text {
      color: #4a90e2;
      font-weight: 600;
    }
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 48rpx;
      height: 4rpx;
      background: #4a90e2;
      border-radius: 2rpx;
    }
  }
}

.tab-text {
  font-size: 28rpx;
  color: #666;
}

.tab-badge {
  background: #e74c3c;
  color: #fff;
  font-size: 20rpx;
  padding: 2rpx 8rpx;
  border-radius: 10rpx;
  margin-left: 8rpx;
  min-width: 28rpx;
  text-align: center;
}

.order-list {
  padding: 20rpx;
}

.order-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.order-no {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.order-status {
  font-size: 24rpx;
  padding: 6rpx 16rpx;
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

.card-route {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: #f9f9f9;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}

.route-point {
  flex: 1;
  display: flex;
  align-items: center;

  &.start .point-dot {
    background: #4a90e2;
  }

  &.end .point-dot {
    background: #e74c3c;
  }
}

.point-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  margin-right: 12rpx;
}

.point-name {
  font-size: 26rpx;
  color: #333;
}

.route-line {
  width: 60rpx;
  height: 2rpx;
  background: #ddd;
  margin: 0 8rpx;
  position: relative;

  &::before {
    content: '→';
    position: absolute;
    top: -24rpx;
    left: 50%;
    transform: translateX(-50%);
    font-size: 24rpx;
    color: #999;
  }
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-left {
  display: flex;
  flex-direction: column;
}

.delivery-type {
  font-size: 24rpx;
  color: #4a90e2;
  margin-bottom: 4rpx;
}

.order-time {
  font-size: 22rpx;
  color: #999;
}

.footer-right {
  display: flex;
  align-items: center;
}

.btn-action {
  height: 64rpx;
  padding: 0 24rpx;
  font-size: 26rpx;
  border-radius: 32rpx;
  border: none;

  &.cancel {
    background: #f5f5f5;
    color: #666;
  }

  &::after {
    border: none;
  }
}

.delivering-text {
  font-size: 26rpx;
  color: #27ae60;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
}

.empty-img {
  width: 200rpx;
  height: 200rpx;
  margin-bottom: 24rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>