<template>
  <view class="track-page">
    <!-- 顶部导航 -->
    <view class="header">
      <view class="nav-bar">
        <text class="nav-title">配送追踪</text>
      </view>
    </view>

    <!-- 订单状态 -->
    <view class="status-section">
      <view class="status-card" :class="order.status?.toLowerCase()">
        <text class="status-icon">{{ getStatusIcon(order.status) }}</text>
        <text class="status-text">{{ getStatusText(order.status) }}</text>
        <text class="status-desc">{{ getStatusDesc(order.status) }}</text>
      </view>
    </view>

    <!-- 配送路线 -->
    <view class="route-section">
      <view class="route-card">
        <view class="route-header">
          <text class="route-title">配送路线</text>
        </view>
        <view class="route-points">
          <view class="route-point start">
            <view class="point-marker">
              <view class="marker-dot"></view>
            </view>
            <view class="point-info">
              <text class="point-label">起点</text>
              <text class="point-name">{{ getBuildingName(order.sourceBuildingId) }}</text>
            </view>
          </view>

          <view class="route-line"></view>

          <view class="route-point end">
            <view class="point-marker">
              <view class="marker-dot end"></view>
            </view>
            <view class="point-info">
              <text class="point-label">终点</text>
              <text class="point-name">{{ getBuildingName(order.targetBuildingId) }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 配送信息 -->
    <view class="info-section">
      <view class="info-card">
        <view class="info-row">
          <text class="info-label">订单编号</text>
          <text class="info-value">{{ order.orderNo }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">配送方式</text>
          <text class="info-value">{{ order.deliveryType === 'AGV' ? '地面配送' : '无人机配送' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">下单时间</text>
          <text class="info-value">{{ formatTime(order.createTime) }}</text>
        </view>
        <view class="info-row" v-if="order.estimatedTime">
          <text class="info-label">预计送达</text>
          <text class="info-value">{{ order.estimatedTime }} 分钟</text>
        </view>
      </view>
    </view>

    <!-- 实时位置 -->
    <view class="location-section" v-if="order.status === 'DELIVERING'">
      <view class="info-card">
        <view class="info-title">实时位置</view>
        <view class="location-info">
          <text class="location-text">配送员正在路上...</text>
          <view class="location-coords" v-if="resourceLocation">
            <text>X: {{ resourceLocation.x?.toFixed(2) }}</text>
            <text>Y: {{ resourceLocation.y?.toFixed(2) }}</text>
            <text>Z: {{ resourceLocation.z?.toFixed(2) }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 加载状态 -->
    <view v-if="loading" class="loading-mask">
      <text>加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrderDetail } from '@/api/order'
import { useUserStore } from '@/store'

const userStore = useUserStore()
const orderId = ref(null)
const order = ref({})
const loading = ref(false)
const resourceLocation = ref(null)
let ws = null

const statusMap = {
  PENDING: '待取货',
  DELIVERING: '配送中',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

const statusDescMap = {
  PENDING: '配送员即将取货',
  DELIVERING: '配送员正在配送中',
  COMPLETED: '订单已完成',
  CANCELLED: '订单已取消'
}

const statusIconMap = {
  PENDING: '📦',
  DELIVERING: '🚚',
  COMPLETED: '✅',
  CANCELLED: '❌'
}

onLoad((options) => {
  orderId.value = parseInt(options.id)
  if (orderId.value) {
    fetchDetail()
  }
})

onMounted(() => {
  connectWebSocket()
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
})

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getOrderDetail(orderId.value)
    order.value = res.data || {}
  } catch (e) {
    console.error('获取订单详情失败', e)
  } finally {
    loading.value = false
  }
}

function connectWebSocket() {
  const wsUrl = `ws://${window.location.host}/ws/delivery`
  ws = new WebSocket(wsUrl)

  ws.onmessage = (event) => {
    try {
      const msg = JSON.parse(event.data)
      if (msg.type === 'RESOURCE_LOCATION' && msg.data.orderId === orderId.value) {
        resourceLocation.value = {
          x: msg.data.x,
          y: msg.data.y,
          z: msg.data.z
        }
      } else if (msg.type === 'ORDER_STATUS' && msg.data.orderId === orderId.value) {
        order.value.status = msg.data.status
      }
    } catch (e) {
      console.error('解析消息失败', e)
    }
  }
}

function getStatusText(status) {
  return statusMap[status] || '未知'
}

function getStatusDesc(status) {
  return statusDescMap[status] || ''
}

function getStatusIcon(status) {
  return statusIconMap[status] || '📋'
}

function getBuildingName(id) {
  if (!id) return '未知'
  const b = userStore.buildings.find(b => b.id === id) ||
            userStore.warehouses.find(w => w.id === id)
  return b?.name || '未知'
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`
}
</script>

<style lang="scss">
.track-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: linear-gradient(135deg, #4a90e2, #6bb3ff);
  padding: 40px 16px 20px;
}

.nav-bar {
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-title {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.status-section {
  margin: 12px;
}

.status-card {
  background: linear-gradient(135deg, #b8944f, #c06a4a);
  border-radius: 12px;
  padding: 24px;
  color: #fff;
  text-align: center;

  &.pending {
    background: linear-gradient(135deg, #ff9800, #ffb74d);
  }

  &.delivering {
    background: linear-gradient(135deg, #4caf50, #81c784);
  }

  &.completed {
    background: linear-gradient(135deg, #2196f3, #64b5f6);
  }
}

.status-icon {
  font-size: 40px;
  margin-bottom: 8px;
}

.status-text {
  display: block;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 4px;
}

.status-desc {
  display: block;
  font-size: 13px;
  opacity: 0.9;
}

.route-section, .info-section, .location-section {
  margin: 12px;
}

.route-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

.route-header {
  margin-bottom: 16px;
}

.route-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.route-points {
  padding-left: 4px;
}

.route-point {
  display: flex;
  align-items: center;
}

.point-marker {
  margin-right: 12px;
}

.marker-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #4caf50;

  &.end {
    background: #f44336;
  }
}

.point-info {
  flex: 1;
}

.point-label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-bottom: 2px;
}

.point-name {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.route-line {
  width: 2px;
  height: 30px;
  background: #ddd;
  margin-left: 5px;
  margin-top: 8px;
  margin-bottom: 8px;
}

.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

.info-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 14px;
  color: #666;
}

.info-value {
  font-size: 14px;
  color: #333;
}

.location-info {
  text-align: center;
  padding: 12px 0;
}

.location-text {
  font-size: 14px;
  color: #666;
}

.location-coords {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.loading-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
</style>
