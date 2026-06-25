<template>
  <view class="my-page">
    <!-- 用户信息头部 -->
    <view class="user-header">
      <view class="user-card">
        <image
          class="user-avatar"
          :src="userInfo.avatarUrl || '/static/images/touxiang_01.png'"
          mode="aspectFill"
        />
        <view class="user-info">
          <template v-if="isLoggedIn">
            <text class="user-name">{{ userInfo.nickname || userInfo.studentName || '同学' }}</text>
            <text class="user-id" v-if="userInfo.studentId">学号 {{ userInfo.studentId }}</text>
          </template>
          <template v-else>
            <text class="user-name login-hint" @tap="goLogin">点击登录 / 注册</text>
            <text class="user-id">登录后享受更多权益</text>
          </template>
        </view>
        <view v-if="isLoggedIn" class="setting-icon" @tap="showLogout = true">
          <uni-icons type="gear" size="22" color="#fff" />
        </view>
      </view>

      <!-- 数据统计 -->
      <view class="stat-bar">
        <view class="stat-item" @tap="goOrders('PENDING')">
          <text class="stat-num">{{ stats.pending }}</text>
          <text class="stat-label">待支付</text>
        </view>
        <view class="stat-item" @tap="goOrders('WAITING_PICKUP')">
          <text class="stat-num">{{ stats.waiting }}</text>
          <text class="stat-label">待取餐</text>
        </view>
        <view class="stat-item" @tap="goOrders('COMPLETED')">
          <text class="stat-num">{{ stats.completed }}</text>
          <text class="stat-label">已完成</text>
        </view>
        <view class="stat-item" @tap="goOrders('')">
          <text class="stat-num">{{ stats.all }}</text>
          <text class="stat-label">全部</text>
        </view>
      </view>
    </view>

    <!-- 我的订单快捷入口 -->
    <view class="quick-orders">
      <view class="quick-row">
        <view class="quick-item" @tap="goOrders('PENDING')">
          <uni-icons type="wallet" size="28" color="#ec664c" />
          <text class="quick-label">待支付</text>
        </view>
        <view class="quick-item" @tap="goOrders('PAID')">
          <uni-icons type="shop" size="28" color="#fa8c16" />
          <text class="quick-label">待接单</text>
        </view>
        <view class="quick-item" @tap="goOrders('WAITING_PICKUP')">
          <uni-icons type="paperplane" size="28" color="#52c41a" />
          <text class="quick-label">待取餐</text>
        </view>
        <view class="quick-item" @tap="goOrders('COMPLETED')">
          <uni-icons type="star" size="28" color="#1890ff" />
          <text class="quick-label">已完成</text>
        </view>
        <view class="quick-item" @tap="goOrders('CANCELLED')">
          <uni-icons type="redo" size="28" color="#999" />
          <text class="quick-label">退款/取消</text>
        </view>
      </view>
    </view>

    <!-- 功能列表 -->
    <view class="menu-list">
      <view class="menu-item" @tap="goAddress">
        <uni-icons type="location" size="20" color="#ec664c" />
        <text class="menu-label">收货地址</text>
        <uni-icons type="right" size="14" color="#ccc" />
      </view>
      <view class="menu-item" @tap="goCoupon">
        <uni-icons type="gift" size="20" color="#fa8c16" />
        <text class="menu-label">我的优惠券</text>
        <text class="menu-extra" v-if="couponCount">{{ couponCount }}张</text>
        <uni-icons type="right" size="14" color="#ccc" />
      </view>
      <view class="menu-item" @tap="goFavorite">
        <uni-icons type="heart" size="20" color="#eb2f96" />
        <text class="menu-label">我的收藏</text>
        <uni-icons type="right" size="14" color="#ccc" />
      </view>
      <view class="menu-item" @tap="callService">
        <uni-icons type="headphones" size="20" color="#1890ff" />
        <text class="menu-label">联系客服</text>
        <uni-icons type="right" size="14" color="#ccc" />
      </view>
      <view class="menu-item" @tap="goAbout">
        <uni-icons type="info" size="20" color="#52c41a" />
        <text class="menu-label">关于我们</text>
        <uni-icons type="right" size="14" color="#ccc" />
      </view>
    </view>

    <view v-if="isLoggedIn" class="logout-btn" @tap="showLogout = true">退出登录</view>

    <!-- 退出确认 -->
    <view v-if="showLogout" class="modal-mask" @tap="showLogout = false" />
    <view v-if="showLogout" class="modal">
      <text class="modal-title">确认退出登录？</text>
      <view class="modal-actions">
        <view class="modal-btn cancel" @tap="showLogout = false">取消</view>
        <view class="modal-btn confirm" @tap="handleLogout">退出</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store'
import { getOrderList } from '@/api/order'

const userStore = useUserStore()

const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo || {})

const stats = ref({ pending: 0, waiting: 0, completed: 0, all: 0 })
const couponCount = ref(0)
const showLogout = ref(false)

onShow(() => {
  if (isLoggedIn.value) {
    fetchStats()
  }
})

async function fetchStats() {
  try {
    const res = await getOrderList({ page: 1, size: 200 })
    const list = res.data?.records || res.data?.list || res.data || []
    stats.value.all = list.length
    stats.value.pending = list.filter(o => o.status === 'PENDING').length
    stats.value.waiting = list.filter(o => ['DELIVERING', 'DISPATCHED'].includes(o.status)).length
    stats.value.completed = list.filter(o => o.status === 'COMPLETED').length
  } catch (e) {
    // 静默
  }
}

function goLogin() {
  uni.navigateTo({ url: '/pages/login/login' })
}

function goOrders(status) {
  if (!isLoggedIn.value) {
    goLogin()
    return
  }
  // tabBar 页面用 switchTab，但订单 tab 不支持参数；先切到订单页
  uni.switchTab({ url: '/pages/order/order' })
}

function goAddress() {
  if (!isLoggedIn.value) {
    goLogin()
    return
  }
  uni.navigateTo({ url: '/pages/address/list' })
}

function goCoupon() {
  uni.showToast({ title: '优惠券功能开发中', icon: 'none' })
}

function goFavorite() {
  uni.showToast({ title: '收藏功能开发中', icon: 'none' })
}

function callService() {
  uni.showModal({
    title: '联系客服',
    content: '客服电话：400-000-0000\n工作时间：9:00 - 22:00',
    showCancel: false,
    confirmText: '知道了'
  })
}

function goAbout() {
  uni.showModal({
    title: '关于城市配送',
    content: '城市配送 - 智能配送系统\n版本 1.0.0\n为城市生活提供便捷的配送服务',
    showCancel: false,
    confirmText: '知道了'
  })
}

function handleLogout() {
  showLogout.value = false
  userStore.logout()
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.my-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: calc(env(safe-area-inset-bottom) + 40rpx);
}

/* 用户头部 */
.user-header {
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  padding: calc(var(--status-bar-height, 44px) + 30rpx) 30rpx 0;
  padding-bottom: 60rpx;
}

.user-card {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
  background: #fff;
}

.user-info {
  flex: 1;
  margin-left: 24rpx;
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #fff;
}

.login-hint {
  font-size: 32rpx;
}

.user-id {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.85);
  margin-top: 8rpx;
}

.setting-icon {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 数据统计 */
.stat-bar {
  display: flex;
  background: #fff;
  margin-top: 30rpx;
  border-radius: 12rpx;
  padding: 24rpx 0;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 22rpx;
  color: #666;
  margin-top: 6rpx;
}

/* 快捷订单 */
.quick-orders {
  background: #fff;
  margin: 16rpx 24rpx 0;
  border-radius: 12rpx;
  padding: 24rpx 0;
}

.quick-row {
  display: flex;
}

.quick-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
}

.quick-label {
  font-size: 22rpx;
  color: #666;
}

/* 功能列表 */
.menu-list {
  background: #fff;
  margin: 16rpx 24rpx 0;
  border-radius: 12rpx;
  padding: 0 24rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 0;
  border-bottom: 1rpx solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.menu-label {
  flex: 1;
  font-size: 28rpx;
  color: #333;
  margin-left: 16rpx;
}

.menu-extra {
  font-size: 24rpx;
  color: #ec664c;
  margin-right: 8rpx;
}

/* 退出登录 */
.logout-btn {
  margin: 40rpx 24rpx 0;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: #fff;
  border-radius: 12rpx;
  color: #ec664c;
  font-size: 30rpx;
}

/* 退出确认弹窗 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

.modal {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: #fff;
  border-radius: 16rpx;
  width: 560rpx;
  z-index: 1000;
  overflow: hidden;
}

.modal-title {
  display: block;
  text-align: center;
  font-size: 30rpx;
  color: #333;
  padding: 48rpx 30rpx 32rpx;
}

.modal-actions {
  display: flex;
  border-top: 1rpx solid #eee;
}

.modal-btn {
  flex: 1;
  text-align: center;
  padding: 26rpx 0;
  font-size: 30rpx;

  &.cancel {
    color: #666;
    border-right: 1rpx solid #eee;
  }

  &.confirm {
    color: #ec664c;
    font-weight: 600;
  }
}
</style>
