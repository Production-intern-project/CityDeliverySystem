<template>
  <view class="order-page">
    <view class="order-tabs">
      <scroll-view scroll-x class="tabs-scroll">
        <text
          v-for="tab in tabs"
          :key="tab.value"
          class="tab-item"
          :class="{ active: currentTab === tab.value }"
          @tap="switchTab(tab.value)"
        >{{ tab.label }}</text>
      </scroll-view>
    </view>

    <view class="order-list">
      <view
        v-for="order in orders"
        :key="order.id"
        class="order-card"
        @tap="goDetail(order)"
      >
        <view class="order-header">
          <view class="order-info">
            <text class="order-no">订单号: {{ order.orderNo }}</text>
            <text class="order-desc">{{ getOrderDesc(order) }}</text>
          </view>
          <text class="order-status" :class="order.status.toLowerCase()">{{ getStatusText(order.status) }}</text>
        </view>
        <view class="order-body">
          <view class="delivery-info">
            <text class="delivery-icon">{{ getDeliveryIcon(order.deliveryType) }}</text>
            <text class="delivery-type">{{ getDeliveryTypeName(order.deliveryType) }}</text>
          </view>
          <view class="goods-info">
            <text class="goods-name">{{ order.goodsName }}</text>
            <text v-if="order.goodsWeight" class="goods-weight">重量: {{ order.goodsWeight }}kg</text>
          </view>
        </view>
        <view class="order-footer">
          <text class="order-time">{{ formatTime(order.createTime) }}</text>
        </view>
        <view class="order-actions" v-if="showActions(order.status)">
          <view v-if="['PENDING', 'PREPARING'].includes(order.status)" class="action-btn cancel" @tap.stop="handleCancel(order)">
            取消订单
          </view>
          <view v-if="order.status === 'DELIVERING'" class="action-btn primary" @tap.stop="handleConfirm(order)">
            确认收货
          </view>
        </view>
      </view>

      <view v-if="loading" class="load-tip">
        <uni-load-more status="loading" />
      </view>
      <view v-else-if="!hasMore && orders.length" class="load-tip">
        <uni-load-more status="noMore" />
      </view>
      <view v-if="!orders.length && !loading" class="empty-state">
        <text class="empty-text">暂无订单</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getOrderList, cancelOrder, confirmOrder } from '@/api/order'

const tabs = [
  { label: '全部', value: '' },
  { label: '待配送', value: 'PENDING' },
  { label: '准备中', value: 'PREPARING' },
  { label: '配送中', value: 'DELIVERING' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const currentTab = ref('')
const orders = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)

const statusMap = {
  PENDING: '待配送',
  PREPARING: '准备中',
  DISPATCHED: '已分派',
  DELIVERING: '配送中',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

onShow(() => {
  refreshOrders()
})

onPullDownRefresh(async () => {
  await refreshOrders()
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  if (hasMore.value && !loading.value) {
    page.value++
    fetchOrders()
  }
})

function refreshOrders() {
  page.value = 1
  hasMore.value = true
  orders.value = []
  fetchOrders()
}

function fetchOrders() {
  loading.value = true
  const params = { page: page.value, size: 10 }
  if (currentTab.value) params.status = currentTab.value

  getOrderList(params).then(res => {
    const list = res.data?.records || res.data?.list || res.data || []
    orders.value.push(...list)
    const total = res.data?.total || list.length
    hasMore.value = orders.value.length < total
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
}

function switchTab(value) {
  currentTab.value = value
  refreshOrders()
}

function getStatusText(status) {
  return statusMap[status] || '未知'
}

function getDeliveryIcon(type) {
  return type === 'UAV' ? '✈️' : '🤖'
}

function getDeliveryTypeName(type) {
  return type === 'UAV' ? '无人机配送' : '地面AGV配送'
}

function getOrderDesc(order) {
  return `${order.warehouseName || '仓库'} → ${order.destinationName || '目的地'}`
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

function showActions(status) {
  return ['PENDING', 'PREPARING', 'DELIVERING'].includes(status)
}

function goDetail(order) {
  uni.navigateTo({ url: `/pages/order/detail?id=${order.id}` })
}

async function handleCancel(order) {
  const res = await uni.showModal({ title: '提示', content: '确认取消订单？' })
  if (res.confirm) {
    try {
      await cancelOrder(order.id)
      uni.showToast({ title: '已取消', icon: 'success' })
      refreshOrders()
    } catch (e) {
      uni.showToast({ title: '取消失败', icon: 'none' })
    }
  }
}

async function handleConfirm(order) {
  const res = await uni.showModal({ title: '提示', content: '确认已收到货物？' })
  if (res.confirm) {
    try {
      await confirmOrder(order.id)
      uni.showToast({ title: '已确认收货', icon: 'success' })
      refreshOrders()
    } catch (e) {
      uni.showToast({ title: '操作失败', icon: 'none' })
    }
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f0f2f5;
}

.order-page {
  min-height: 100vh;
  background: #f0f2f5;
}

.order-tabs {
  background: #fff;
  padding: 0 20rpx;
  position: sticky;
  top: 0;
  z-index: 10;
}

.tabs-scroll {
  white-space: nowrap;
}

.tab-item {
  display: inline-block;
  font-size: 28rpx;
  color: #666;
  padding: 24rpx 20rpx;
  position: relative;

  &.active {
    color: #1677ff;
    font-weight: 600;

    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 48rpx;
      height: 4rpx;
      background: #1677ff;
      border-radius: 2rpx;
    }
  }
}

.order-list {
  padding: 16rpx 24rpx;
}

.order-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20rpx;
}

.order-info {
  flex: 1;
}

.order-no {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-bottom: 8rpx;
}

.order-desc {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.order-status {
  font-size: 26rpx;
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  background: #f0f0f0;
  color: #666;
}

.order-status.pending {
  background: #fff7e6;
  color: #fa8c16;
}

.order-status.preparing {
  background: #e6f7ff;
  color: #1890ff;
}

.order-status.dispatched, .order-status.delivering {
  background: #f6ffed;
  color: #52c41a;
}

.order-status.completed {
  background: #f6ffed;
  color: #52c41a;
}

.order-status.cancelled {
  background: #f5f5f5;
  color: #999;
}

.order-body {
  display: flex;
  justify-content: space-between;
  padding: 20rpx;
  background: #f9f9f9;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
}

.delivery-info {
  display: flex;
  align-items: center;
}

.delivery-icon {
  font-size: 36rpx;
  margin-right: 12rpx;
}

.delivery-type {
  font-size: 26rpx;
  color: #666;
}

.goods-info {
  text-align: right;
}

.goods-name {
  font-size: 28rpx;
  color: #333;
  display: block;
  margin-bottom: 4rpx;
}

.goods-weight {
  font-size: 24rpx;
  color: #999;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

.order-time {
  font-size: 24rpx;
  color: #999;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 20rpx;
  gap: 20rpx;
}

.action-btn {
  font-size: 26rpx;
  color: #666;
  border: 2rpx solid #ddd;
  border-radius: 32rpx;
  padding: 12rpx 36rpx;
  text-align: center;

  &.primary {
    background: #1677ff;
    color: #fff;
    border-color: #1677ff;
  }

  &.cancel {
    color: #fa541c;
    border-color: #fa541c;
  }
}

.load-tip {
  padding: 30rpx 0;
  text-align: center;
}

.empty-state {
  text-align: center;
  padding: 120rpx 0;
}

.empty-text {
  color: #999;
  font-size: 28rpx;
}
</style>
