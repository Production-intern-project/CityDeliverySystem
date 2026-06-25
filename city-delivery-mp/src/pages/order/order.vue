<template>
  <view class="order-page">
    <!-- Tab 状态筛选 -->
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

    <!-- 订单列表 -->
    <view class="order-list">
      <view
        v-for="order in orders"
        :key="order.id"
        class="order-card"
        @tap="goDetail(order)"
      >
        <!-- 订单头部 -->
        <view class="order-header">
          <text class="order-shop">{{ order.shopName }}</text>
          <text class="order-status" :class="'status-' + order.status">{{ getStatusText(order.status) }}</text>
        </view>
        <!-- 商品预览 -->
        <view class="order-goods">
          <image
            v-for="(item, idx) in order.items.slice(0, 4)"
            :key="idx"
            class="goods-thumb"
            :src="item.imageUrl"
            mode="aspectFill"
          />
          <view v-if="order.items.length > 4" class="goods-more">
            <text>+{{ order.items.length - 4 }}</text>
          </view>
        </view>
        <!-- 订单底部 -->
        <view class="order-footer">
          <text class="order-count">共{{ getTotalCount(order) }}件</text>
          <text class="order-total">合计 ¥{{ (order.totalAmount / 100).toFixed(2) }}</text>
        </view>
        <!-- 操作按钮 -->
        <view class="order-actions" v-if="showActions(order.status)">
          <view v-if="order.status === 'WAITING_PICKUP'" class="action-btn primary" @tap.stop="goPickup(order)">
            查看取件码
          </view>
          <view v-if="order.status === 'CONFIRMED'" class="action-btn primary" @tap.stop="goPickup(order)">
            去取餐
          </view>
          <view v-if="['PENDING', 'PAID', 'CONFIRMED'].includes(order.status)" class="action-btn" @tap.stop="handleCancel(order)">
            取消订单
          </view>
        </view>
      </view>

      <!-- 加载 -->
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
import { getOrderList, cancelOrder } from '@/api/order'

const tabs = [
  { label: '全部', value: '' },
  { label: '待支付', value: 'PENDING' },
  { label: '待接单', value: 'PAID' },
  { label: '制作中', value: 'CONFIRMED' },
  { label: '待取餐', value: 'WAITING_PICKUP' },
  { label: '已完成', value: 'COMPLETED' }
]

const currentTab = ref('')
const orders = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)

const statusMap = {
  PENDING: '待支付',
  PAID: '待接单',
  CONFIRMED: '制作中',
  COOKING: '制作中',
  WAITING_PICKUP: '待取餐',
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

function getTotalCount(order) {
  return order.items?.reduce((sum, item) => sum + (item.quantity || 1), 0) || 0
}

function showActions(status) {
  return ['PENDING', 'PAID', 'CONFIRMED', 'COOKING', 'WAITING_PICKUP'].includes(status)
}

function goDetail(order) {
  uni.navigateTo({ url: `/pages/order/detail?id=${order.id}` })
}

function goPickup(order) {
  uni.navigateTo({ url: `/pages/order/pickup?id=${order.id}` })
}

async function handleCancel(order) {
  try {
    await uni.showModal({ title: '提示', content: '确认取消订单？' })
    await cancelOrder(order.id)
    uni.showToast({ title: '已取消', icon: 'success' })
    refreshOrders()
  } catch (e) {
    // 用户取消操作
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.order-page {
  min-height: 100vh;
  background: #f7f8fa;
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
    color: #ec664c;
    font-weight: 600;

    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 48rpx;
      height: 4rpx;
      background: #ec664c;
      border-radius: 2rpx;
    }
  }
}

.order-list {
  padding: 16rpx 24rpx;
}

.order-card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.order-shop {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.order-status {
  font-size: 26rpx;
  font-weight: 500;

  &.status-PENDING, &.status-PAID {
    color: #ec664c;
  }
  &.status-COMPLETED {
    color: #52c41a;
  }
  &.status-CANCELLED {
    color: #999;
  }
  &.status-CONFIRMED, &.status-COOKING, &.status-WAITING_PICKUP, &.status-DELIVERING {
    color: #fa8c16;
  }
}

.order-goods {
  display: flex;
  margin-bottom: 16rpx;
}

.goods-thumb {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  margin-right: 8rpx;
}

.goods-more {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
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

.order-count {
  font-size: 24rpx;
  color: #999;
}

.order-total {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16rpx;
  gap: 16rpx;
}

.action-btn {
  font-size: 24rpx;
  color: #666;
  border: 2rpx solid #ddd;
  border-radius: 32rpx;
  padding: 8rpx 32rpx;
  text-align: center;

  &.primary {
    background: #ec664c;
    color: #fff;
    border-color: #ec664c;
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
