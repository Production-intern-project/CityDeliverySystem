<template>
  <view class="msg-page">
    <!-- 分类 Tab -->
    <view class="msg-tabs">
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

    <!-- 消息列表 -->
    <view class="msg-list">
      <view
        v-for="msg in messages"
        :key="msg.id"
        class="msg-card"
        :class="{ unread: !msg.read }"
        @tap="goTarget(msg)"
      >
        <view class="msg-icon-wrap" :class="'type-' + msg.type">
          <uni-icons :type="getIconType(msg.type)" size="22" color="#fff" />
        </view>
        <view class="msg-main">
          <view class="msg-header">
            <text class="msg-title">{{ msg.title }}</text>
            <text class="msg-time">{{ msg.createTime }}</text>
          </view>
          <text class="msg-content">{{ msg.content }}</text>
        </view>
        <view v-if="!msg.read" class="msg-dot" />
      </view>

      <view v-if="loading" class="load-tip">
        <uni-load-more status="loading" />
      </view>
      <view v-else-if="!hasMore && messages.length" class="load-tip">
        <uni-load-more status="noMore" />
      </view>
      <view v-if="!messages.length && !loading" class="empty">
        <text class="empty-text">暂无消息</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { getMessageList } from '@/api/message'

const tabs = [
  { label: '全部', value: '' },
  { label: '订单', value: 'ORDER' },
  { label: '活动', value: 'PROMOTION' },
  { label: '系统', value: 'SYSTEM' }
]

const currentTab = ref('')
const messages = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)

onShow(() => {
  refresh()
})

onPullDownRefresh(async () => {
  await refresh()
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  if (hasMore.value && !loading.value) {
    page.value++
    fetchMessages()
  }
})

function refresh() {
  page.value = 1
  hasMore.value = true
  messages.value = []
  fetchMessages()
}

function switchTab(value) {
  currentTab.value = value
  refresh()
}

function fetchMessages() {
  loading.value = true
  const params = { page: page.value, size: 20 }
  if (currentTab.value) params.type = currentTab.value

  getMessageList(params).then(res => {
    const list = res.data?.records || res.data?.list || res.data || []
    messages.value.push(...list)
    const total = res.data?.total || list.length
    hasMore.value = messages.value.length < total
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
}

function getIconType(type) {
  const map = {
    ORDER: 'shop',
    PROMOTION: 'gift',
    SYSTEM: 'info',
    COUPON: 'wallet'
  }
  return map[type] || 'sound'
}

function goTarget(msg) {
  // 根据消息跳转目标
  if (msg.type === 'ORDER' && msg.orderId) {
    uni.navigateTo({ url: `/pages/order/detail?id=${msg.orderId}` })
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.msg-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.msg-tabs {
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
  padding: 24rpx 24rpx;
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

.msg-list {
  padding: 16rpx 24rpx;
}

.msg-card {
  display: flex;
  align-items: flex-start;
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;

  &.unread {
    background: #fffbf7;
  }
}

.msg-icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #ec664c;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 16rpx;

  &.type-PROMOTION {
    background: #fa8c16;
  }
  &.type-SYSTEM {
    background: #1890ff;
  }
  &.type-COUPON {
    background: #52c41a;
  }
}

.msg-main {
  flex: 1;
  overflow: hidden;
}

.msg-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8rpx;
}

.msg-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.msg-time {
  font-size: 22rpx;
  color: #999;
  margin-left: 16rpx;
  flex-shrink: 0;
}

.msg-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.msg-dot {
  width: 16rpx;
  height: 16rpx;
  background: #ff5733;
  border-radius: 50%;
  margin-left: 12rpx;
  margin-top: 10rpx;
  flex-shrink: 0;
}

.load-tip {
  padding: 30rpx 0;
  text-align: center;
}

.empty {
  padding: 200rpx 0;
  text-align: center;
}

.empty-text {
  color: #999;
  font-size: 28rpx;
}
</style>
