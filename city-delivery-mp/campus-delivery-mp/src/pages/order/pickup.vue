<template>
  <view class="pickup-page">
    <!-- 顶部说明 -->
    <view class="top-tip">
      <uni-icons type="info" size="16" color="#ec664c" />
      <text>请向商家出示以下取餐码完成取餐</text>
    </view>

    <!-- 大号取餐码卡片 -->
    <view class="code-card">
      <text class="code-label">取餐码</text>
      <view class="code-display">
        <text class="code-digit" v-for="(d, idx) in codeDigits" :key="idx">{{ d }}</text>
      </view>
      <text class="code-sub" v-if="order.shopName">{{ order.shopName }}</text>
      <text class="code-sub" v-if="order.pickupExpiryTime">有效期至 {{ order.pickupExpiryTime }}</text>

      <!-- 条形码风格条 -->
      <view class="barcode">
        <view
          v-for="(w, idx) in barcodeBars"
          :key="idx"
          class="bar"
          :style="{ width: w + 'rpx' }"
        />
      </view>
    </view>

    <!-- 订单概要 -->
    <view class="summary-card">
      <view class="summary-row">
        <text class="summary-label">订单号</text>
        <text class="summary-value" user-select>{{ order.orderNo }}</text>
      </view>
      <view class="summary-row">
        <text class="summary-label">商品</text>
        <text class="summary-value">{{ goodsText }}</text>
      </view>
      <view class="summary-row">
        <text class="summary-label">金额</text>
        <text class="summary-value price">¥{{ (order.totalAmount / 100).toFixed(2) }}</text>
      </view>
    </view>

    <!-- 操作 -->
    <view class="actions">
      <view class="action-btn primary" @tap="copyCode">
        <uni-icons type="paperclip" size="16" color="#fff" />
        <text>复制取餐码</text>
      </view>
      <view class="action-btn" @tap="goDetail">查看订单详情</view>
    </view>

    <!-- 提示信息 -->
    <view class="tips">
      <text class="tips-title">温馨提示</text>
      <text class="tips-line">· 取餐码仅限本订单使用</text>
      <text class="tips-line">· 请在营业时间内取餐</text>
      <text class="tips-line">· 如有问题请联系商家或客服</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getOrderDetail, getPickupCode } from '@/api/order'

const orderId = ref(null)
const order = ref({})

// 把取餐码拆成单个数字，方便加大显示
const codeDigits = computed(() => {
  const code = order.value.pickupCode || ''
  if (!code) return ['-', '-', '-', '-', '-', '-']
  return code.toString().split('')
})

// 用确定性算法生成假条形码宽条（纯视觉装饰）
const barcodeBars = computed(() => {
  const code = order.value.pickupCode || '000000'
  const bars = []
  for (let i = 0; i < 40; i++) {
    const seed = code.charCodeAt(i % code.length) + i
    bars.push((seed % 3) + 2) // 2~4rpx
  }
  return bars
})

const goodsText = computed(() => {
  if (!order.value.items || !order.value.items.length) return ''
  const names = order.value.items.map(i => i.name)
  return names.join('、')
})

onLoad((options) => {
  orderId.value = parseInt(options.id)
})

onShow(() => {
  if (orderId.value) fetchData()
})

async function fetchData() {
  try {
    // 先拉订单详情（含 pickupCode）
    const res = await getOrderDetail(orderId.value)
    order.value = res.data || {}
    uni.setNavigationBarTitle({ title: order.value.shopName || '取餐码' })

    // 如果详情没有取餐码，再单独查
    if (!order.value.pickupCode) {
      try {
        const codeRes = await getPickupCode(orderId.value)
        order.value.pickupCode = codeRes.data?.code || codeRes.data
      } catch (e) {
        // 静默
      }
    }
  } catch (e) {
    console.error('获取取餐码失败', e)
  }
}

function copyCode() {
  if (!order.value.pickupCode) {
    uni.showToast({ title: '暂无取餐码', icon: 'none' })
    return
  }
  uni.setClipboardData({
    data: order.value.pickupCode.toString(),
    success: () => {
      uni.showToast({ title: '已复制', icon: 'success' })
    }
  })
}

function goDetail() {
  uni.redirectTo({ url: `/pages/order/detail?id=${orderId.value}` })
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.pickup-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24rpx;
}

.top-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  font-size: 26rpx;
  color: #ec664c;
  padding: 16rpx 0;
}

/* 取餐码卡片 */
.code-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 60rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 24rpx rgba(236, 102, 76, 0.08);
}

.code-label {
  font-size: 28rpx;
  color: #999;
  margin-bottom: 24rpx;
}

.code-display {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.code-digit {
  width: 88rpx;
  height: 120rpx;
  line-height: 120rpx;
  text-align: center;
  font-size: 72rpx;
  font-weight: 700;
  color: #ec664c;
  background: linear-gradient(180deg, #fff5f2, #fff);
  border: 2rpx solid #ffe0d6;
  border-radius: 12rpx;
  font-family: 'Courier New', monospace;
}

.code-sub {
  font-size: 24rpx;
  color: #666;
  margin-top: 8rpx;

  &:first-of-type {
    font-size: 28rpx;
    color: #333;
    font-weight: 600;
  }
}

.barcode {
  display: flex;
  align-items: flex-end;
  gap: 2rpx;
  height: 60rpx;
  margin-top: 36rpx;
  padding: 8rpx 0;
}

.bar {
  height: 100%;
  background: #333;
}

/* 订单概要 */
.summary-card {
  background: #fff;
  border-radius: 12rpx;
  padding: 8rpx 24rpx;
  margin-bottom: 32rpx;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f9f9f9;

  &:last-child {
    border-bottom: none;
  }
}

.summary-label {
  font-size: 26rpx;
  color: #666;
  flex-shrink: 0;
}

.summary-value {
  font-size: 26rpx;
  color: #333;
  text-align: right;
  margin-left: 30rpx;
  word-break: break-all;
  max-width: 420rpx;

  &.price {
    color: #ec664c;
    font-weight: 700;
  }
}

/* 操作按钮 */
.actions {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 40rpx;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 30rpx;
  border-radius: 44rpx;
  color: #666;
  border: 2rpx solid #ddd;
  background: #fff;

  &.primary {
    background: linear-gradient(125deg, #ec684e, #ff9d5a);
    color: #fff;
    border-color: transparent;
  }
}

/* 温馨提示 */
.tips {
  padding: 24rpx 8rpx;
}

.tips-title {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 12rpx;
}

.tips-line {
  display: block;
  font-size: 22rpx;
  color: #bbb;
  line-height: 1.8;
}
</style>
