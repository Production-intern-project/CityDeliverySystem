<template>
  <view class="detail-page">
    <view class="status-bar" :class="order.status.toLowerCase()">
      <view class="status-content">
        <view class="status-icon">
          <uni-icons v-if="order.status === 'PENDING'" type="clock" size="40" color="#fff" />
          <uni-icons v-else-if="order.status === 'DELIVERING'" type="spinner-cycle" size="40" color="#fff" />
          <uni-icons v-else-if="order.status === 'COMPLETED'" type="checkmark" size="40" color="#fff" />
          <uni-icons v-else type="close" size="40" color="#fff" />
        </view>
        <view class="status-info">
          <text class="status-text">{{ statusText(order.status) }}</text>
          <text class="status-desc">{{ statusDesc(order.status) }}</text>
        </view>
      </view>
    </view>

    <view class="content">
      <view class="section">
        <view class="section-title">订单信息</view>
        <view class="info-list">
          <view class="info-item">
            <text class="info-label">订单编号</text>
            <text class="info-value">{{ order.orderNo }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">配送方式</text>
            <text class="info-value" :class="{ uav: order.deliveryType === 'UAV' }">
              {{ order.deliveryType === 'AGV' ? '地面配送(AGV)' : '无人机配送(UAV)' }}
            </text>
          </view>
          <view class="info-item">
            <text class="info-label">下单时间</text>
            <text class="info-value">{{ formatTime(order.createTime) }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">完成时间</text>
            <text class="info-value">{{ order.completeTime ? formatTime(order.completeTime) : '-' }}</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-title">配送路线</view>
        <view class="route-card">
          <view class="route-header">
            <view class="route-item start">
              <view class="route-icon">仓</view>
              <view class="route-info">
                <text class="route-name">{{ getBuildingName(order.sourceBuildingId) }}</text>
                <text class="route-type">发货仓库</text>
              </view>
            </view>
          </view>
          <view class="route-arrow">
            <uni-icons type="arrowdown" size="24" color="#999" />
          </view>
          <view class="route-header">
            <view class="route-item end">
              <view class="route-icon dest">目</view>
              <view class="route-info">
                <text class="route-name">{{ getBuildingName(order.targetBuildingId) }}</text>
                <text class="route-type">目的地</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="section" v-if="order.status === 'DELIVERING'">
        <view class="section-title">配送进度</view>
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
        </view>
        <view class="progress-steps">
          <view class="step" :class="{ active: progressPercent > 0 }">
            <view class="step-dot"></view>
            <text class="step-text">已取货</text>
          </view>
          <view class="step" :class="{ active: progressPercent > 50 }">
            <view class="step-dot"></view>
            <text class="step-text">配送中</text>
          </view>
          <view class="step" :class="{ active: progressPercent >= 100 }">
            <view class="step-dot"></view>
            <text class="step-text">已送达</text>
          </view>
        </view>
      </view>
    </view>

    <view class="bottom-bar">
      <button
        v-if="order.status === 'PENDING'"
        class="btn-cancel"
        @tap="handleCancel"
      >
        取消订单
      </button>
      <button
        v-else-if="order.status === 'DELIVERING'"
        class="btn-contact"
      >
        联系配送员
      </button>
      <button
        v-else-if="order.status === 'COMPLETED'"
        class="btn-confirm"
      >
        确认收货
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { getOrderDetail, cancelOrder } from '@/api/order'

const userStore = useUserStore()

const order = ref({})
const progressPercent = ref(30)

onLoad(async (options) => {
  if (options?.id) {
    await loadOrder(options.id)
  }
})

async function loadOrder(id) {
  try {
    const res = await getOrderDetail(id)
    order.value = res.data || {}
    if (order.value.status === 'DELIVERING') {
      progressPercent.value = 50 + Math.random() * 30
    } else if (order.value.status === 'COMPLETED') {
      progressPercent.value = 100
    }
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

function statusDesc(status) {
  const map = {
    PENDING: '配送员正在前往仓库取货',
    DELIVERING: '配送员正在配送途中',
    COMPLETED: '订单已成功送达',
    CANCELLED: '订单已取消'
  }
  return map[status] || ''
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getFullYear()}/${d.getMonth() + 1}/${d.getDate()} ${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`
}

async function handleCancel() {
  uni.showModal({
    title: '确认取消',
    content: '确定要取消这个订单吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await cancelOrder(order.value.id)
          uni.showToast({ title: '取消成功', icon: 'success' })
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
        } catch (e) {
          uni.showToast({ title: '取消失败', icon: 'none' })
        }
      }
    }
  })
}
</script>

<style lang="scss">
.detail-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 140rpx;
}

.status-bar {
  padding: 48rpx 32rpx;
  display: flex;
  align-items: center;

  &.pending {
    background: linear-gradient(135deg, #f39c12, #e67e22);
  }

  &.delivering {
    background: linear-gradient(135deg, #27ae60, #2ecc71);
  }

  &.completed {
    background: linear-gradient(135deg, #27ae60, #2ecc71);
  }

  &.cancelled {
    background: linear-gradient(135deg, #95a5a6, #7f8c8d);
  }
}

.status-content {
  display: flex;
  align-items: center;
}

.status-icon {
  width: 80rpx;
  height: 80rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}

.status-info {
  display: flex;
  flex-direction: column;
}

.status-text {
  font-size: 36rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8rpx;
}

.status-desc {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
}

.content {
  padding: 20rpx;
}

.section {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 20rpx;
}

.info-list {
  display: flex;
  flex-direction: column;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 28rpx;
  color: #999;
}

.info-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;

  &.uav {
    color: #e74c3c;
  }
}

.route-card {
  background: #f9f9f9;
  border-radius: 12rpx;
  padding: 20rpx;
}

.route-header {
  display: flex;
  align-items: center;
}

.route-item {
  display: flex;
  align-items: center;
  flex: 1;

  &.end .route-icon {
    background: #e74c3c;
  }
}

.route-icon {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #4a90e2;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 600;
  margin-right: 16rpx;

  &.dest {
    background: #e74c3c;
  }
}

.route-info {
  display: flex;
  flex-direction: column;
}

.route-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 4rpx;
}

.route-type {
  font-size: 22rpx;
  color: #999;
}

.route-arrow {
  display: flex;
  justify-content: center;
  padding: 12rpx 0;
}

.progress-bar {
  height: 8rpx;
  background: #f0f0f0;
  border-radius: 4rpx;
  overflow: hidden;
  margin-bottom: 24rpx;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4a90e2, #357abd);
  border-radius: 4rpx;
  transition: width 0.5s;
}

.progress-steps {
  display: flex;
  justify-content: space-between;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;

  &.active {
    .step-dot {
      background: #4a90e2;
    }
    .step-text {
      color: #4a90e2;
    }
  }
}

.step-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  background: #ddd;
  margin-bottom: 8rpx;
}

.step-text {
  font-size: 24rpx;
  color: #999;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 24rpx;
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 20rpx;
}

.btn-cancel, .btn-contact, .btn-confirm {
  flex: 1;
  height: 88rpx;
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: 600;
  border: none;

  &::after {
    border: none;
  }
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.btn-contact {
  background: #f0f6ff;
  color: #4a90e2;
}

.btn-confirm {
  background: linear-gradient(135deg, #4a90e2, #357abd);
  color: #fff;
}
</style>