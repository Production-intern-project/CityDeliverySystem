<template>
  <view class="my-page">
    <view class="header">
      <view class="header-bg"></view>
      <view class="user-card">
        <view class="avatar">
          <image class="avatar-img" :src="userStore.userInfo?.avatarUrl || '/static/images/avatar.png'" mode="aspectFill" />
        </view>
        <view class="user-info">
          <text class="username">{{ userStore.userInfo?.username || '用户' }}</text>
          <text class="user-role">{{ userStore.userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}</text>
        </view>
        <view class="edit-btn">
          <uni-icons type="settings" size="24" color="#fff" />
        </view>
      </view>
    </view>

    <view class="stats-card">
      <view class="stat-item">
        <text class="stat-value">{{ stats.total }}</text>
        <text class="stat-label">全部订单</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-value">{{ stats.pending }}</text>
        <text class="stat-label">待取货</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-value">{{ stats.delivering }}</text>
        <text class="stat-label">配送中</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-value">{{ stats.completed }}</text>
        <text class="stat-label">已完成</text>
      </view>
    </view>

    <view class="menu-section">
      <view class="menu-item" @tap="goToOrders('all')">
        <view class="menu-icon orders">
          <uni-icons type="list" size="24" color="#4a90e2" />
        </view>
        <text class="menu-text">全部订单</text>
        <uni-icons type="arrowright" size="20" color="#ccc" />
      </view>
      <view class="menu-item" @tap="goToOrders('pending')">
        <view class="menu-icon pending">
          <uni-icons type="clock" size="24" color="#f39c12" />
        </view>
        <text class="menu-text">待取货</text>
        <view v-if="stats.pending > 0" class="menu-badge">{{ stats.pending }}</view>
        <uni-icons type="arrowright" size="20" color="#ccc" />
      </view>
      <view class="menu-item" @tap="goToOrders('delivering')">
        <view class="menu-icon delivering">
          <uni-icons type="spinner-cycle" size="24" color="#27ae60" />
        </view>
        <text class="menu-text">配送中</text>
        <view v-if="stats.delivering > 0" class="menu-badge">{{ stats.delivering }}</view>
        <uni-icons type="arrowright" size="20" color="#ccc" />
      </view>
      <view class="menu-item" @tap="goToOrders('completed')">
        <view class="menu-icon completed">
          <uni-icons type="checkmark" size="24" color="#27ae60" />
        </view>
        <text class="menu-text">已完成</text>
        <uni-icons type="arrowright" size="20" color="#ccc" />
      </view>
    </view>

    <view class="menu-section">
      <view class="menu-item">
        <view class="menu-icon help">
          <uni-icons type="help" size="24" color="#999" />
        </view>
        <text class="menu-text">帮助中心</text>
        <uni-icons type="arrowright" size="20" color="#ccc" />
      </view>
      <view class="menu-item">
        <view class="menu-icon about">
          <uni-icons type="info" size="24" color="#999" />
        </view>
        <text class="menu-text">关于我们</text>
        <uni-icons type="arrowright" size="20" color="#ccc" />
      </view>
    </view>

    <view class="logout-section">
      <button class="btn-logout" @tap="handleLogout">
        退出登录
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { getOrderList } from '@/api/order'

const userStore = useUserStore()
const orders = ref([])

const stats = computed(() => ({
  total: orders.value.length,
  pending: orders.value.filter(o => o.status === 'PENDING').length,
  delivering: orders.value.filter(o => o.status === 'DELIVERING').length,
  completed: orders.value.filter(o => o.status === 'COMPLETED').length,
  cancelled: orders.value.filter(o => o.status === 'CANCELLED').length
}))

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

function goToOrders(type) {
  uni.switchTab({ url: '/pages/order/list' })
}

function handleLogout() {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}
</script>

<style lang="scss">
.my-page {
  min-height: 100vh;
  background: #f5f5f5;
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

.user-card {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}

.avatar-img {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.username {
  font-size: 36rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8rpx;
}

.user-role {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.6);
}

.edit-btn {
  width: 64rpx;
  height: 64rpx;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stats-card {
  display: flex;
  background: #fff;
  margin: 0 24rpx;
  border-radius: 16rpx;
  padding: 32rpx 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 40rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
}

.stat-divider {
  width: 1px;
  background: #f0f0f0;
}

.menu-section {
  background: #fff;
  margin: 20rpx 24rpx;
  border-radius: 16rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.menu-icon {
  width: 56rpx;
  height: 56rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;

  &.orders {
    background: #f0f6ff;
  }

  &.pending {
    background: #fef5e7;
  }

  &.delivering {
    background: #e8f5e9;
  }

  &.completed {
    background: #e8f5e9;
  }

  &.help {
    background: #f5f5f5;
  }

  &.about {
    background: #f5f5f5;
  }
}

.menu-text {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}

.menu-badge {
  background: #e74c3c;
  color: #fff;
  font-size: 20rpx;
  padding: 2rpx 12rpx;
  border-radius: 20rpx;
  margin-right: 12rpx;
}

.logout-section {
  padding: 40rpx 24rpx;
}

.btn-logout {
  width: 100%;
  height: 88rpx;
  background: #f5f5f5;
  color: #666;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 44rpx;
  border: none;

  &::after {
    border: none;
  }
}
</style>