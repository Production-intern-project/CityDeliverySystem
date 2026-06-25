<template>
  <view class="detail-page">
    <!-- 顶部状态卡 -->
    <view class="status-card" :class="'bg-' + order.status">
      <text class="status-text">{{ getStatusText(order.status) }}</text>
      <text class="status-desc">{{ getStatusDesc(order.status) }}</text>
    </view>

    <!-- 配送地址 -->
    <view class="address-card" v-if="order.address">
      <view class="addr-icon">
        <uni-icons type="location-filled" size="20" color="#ec664c" />
      </view>
      <view class="addr-info">
        <view class="addr-row">
          <text class="addr-name">{{ order.address.contactName }}</text>
          <text class="addr-phone">{{ order.address.contactPhone }}</text>
        </view>
        <text class="addr-detail">{{ formatAddress(order.address) }}</text>
      </view>
    </view>

    <!-- 商家 + 商品 -->
    <view class="shop-block">
      <view class="shop-bar" @tap="goShop">
        <image class="shop-logo" :src="order.shopLogoUrl" mode="aspectFill" />
        <text class="shop-name">{{ order.shopName }}</text>
        <uni-icons type="right" size="14" color="#999" />
      </view>

      <view class="goods-list">
        <view v-for="(item, idx) in order.items" :key="idx" class="goods-item">
          <image class="goods-img" :src="item.imageUrl" mode="aspectFill" />
          <view class="goods-info">
            <text class="goods-name">{{ item.name }}</text>
            <text class="goods-specs" v-if="item.specsText">{{ item.specsText }}</text>
          </view>
          <view class="goods-right">
            <text class="goods-price">¥{{ (item.price / 100).toFixed(2) }}</text>
            <text class="goods-qty">x{{ item.quantity }}</text>
          </view>
        </view>
      </view>

      <!-- 价格明细 -->
      <view class="price-summary">
        <view class="price-row">
          <text class="price-label">商品小计</text>
          <text class="price-value">¥{{ (goodsAmount / 100).toFixed(2) }}</text>
        </view>
        <view class="price-row" v-if="order.deliveryFee > 0">
          <text class="price-label">配送费</text>
          <text class="price-value">¥{{ (order.deliveryFee / 100).toFixed(2) }}</text>
        </view>
        <view class="price-row" v-if="order.discountAmount > 0">
          <text class="price-label">优惠</text>
          <text class="price-value discount">-¥{{ (order.discountAmount / 100).toFixed(2) }}</text>
        </view>
        <view class="price-row total-row">
          <text class="price-label">实付</text>
          <text class="price-value total">¥{{ (order.totalAmount / 100).toFixed(2) }}</text>
        </view>
      </view>
    </view>

    <!-- 订单信息 -->
    <view class="info-block">
      <view class="info-row">
        <text class="info-label">订单号</text>
        <text class="info-value" user-select>{{ order.orderNo }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">下单时间</text>
        <text class="info-value">{{ order.createTime }}</text>
      </view>
      <view class="info-row" v-if="order.payTime">
        <text class="info-label">支付时间</text>
        <text class="info-value">{{ order.payTime }}</text>
      </view>
      <view class="info-row" v-if="order.payMethod">
        <text class="info-label">支付方式</text>
        <text class="info-value">{{ getPayMethodText(order.payMethod) }}</text>
      </view>
      <view class="info-row" v-if="order.remark">
        <text class="info-label">备注</text>
        <text class="info-value">{{ order.remark }}</text>
      </view>
      <view class="info-row" v-if="order.pickupCode">
        <text class="info-label">取餐码</text>
        <text class="info-value pickup-code">{{ order.pickupCode }}</text>
      </view>
    </view>

    <!-- 底部操作 -->
    <view class="footer" v-if="showFooter">
      <view v-if="order.status === 'PENDING'" class="footer-btn primary" @tap="goPay">去支付</view>
      <view
        v-if="['PENDING', 'PAID', 'CONFIRMED', 'COOKING'].includes(order.status)"
        class="footer-btn"
        @tap="handleCancel"
      >取消订单</view>
      <view
        v-if="['CONFIRMED', 'COOKING', 'WAITING_PICKUP'].includes(order.status)"
        class="footer-btn primary"
        @tap="goPickup"
      >查看取件码</view>
      <view
        v-if="order.status === 'WAITING_PICKUP'"
        class="footer-btn primary"
        @tap="handleConfirm"
      >确认取餐</view>
      <view
        v-if="order.status === 'COMPLETED' && !order.reviewed"
        class="footer-btn primary"
        @tap="goReview"
      >去评价</view>
      <view v-if="order.status === 'COMPLETED'" class="footer-btn" @tap="goShop">再来一单</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getOrderDetail, payOrder, cancelOrder, confirmOrder } from '@/api/order'
import { getShopDetail } from '@/api/shop'

const orderId = ref(null)
const order = ref({})
const loading = ref(false)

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

const statusDescMap = {
  PENDING: '请尽快完成支付',
  PAID: '商家正在接单',
  CONFIRMED: '商家正在精心制作',
  COOKING: '商家正在精心制作',
  WAITING_PICKUP: '请凭取餐码取餐',
  DELIVERING: '配送员已出发',
  COMPLETED: '订单已完成，期待您的评价',
  CANCELLED: '订单已取消'
}

const goodsAmount = computed(() => {
  if (!order.value.items) return 0
  return order.value.items.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const showFooter = computed(() => {
  const s = order.value.status
  if (!s) return false
  if (s === 'CANCELLED') return false
  if (s === 'COMPLETED') return true
  return true
})

onLoad((options) => {
  orderId.value = parseInt(options.id)
})

onShow(() => {
  if (orderId.value) fetchDetail()
})

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getOrderDetail(orderId.value)
    order.value = res.data || {}
    uni.setNavigationBarTitle({ title: statusMap[order.value.status] || '订单详情' })
  } catch (e) {
    console.error('获取订单详情失败', e)
  } finally {
    loading.value = false
  }
}

function getStatusText(status) {
  return statusMap[status] || '未知'
}

function getStatusDesc(status) {
  return statusDescMap[status] || ''
}

function getPayMethodText(method) {
  const map = { WECHAT: '微信支付', ALIPAY: '支付宝', BALANCE: '余额支付', CAMPUS_CARD: '校园卡' }
  return map[method] || method || ''
}

function formatAddress(addr) {
  if (!addr) return ''
  return [addr.building, addr.floor ? addr.floor + '层' : '', addr.room].filter(Boolean).join(' ')
}

function goShop() {
  if (order.value.shopId) {
    uni.navigateTo({ url: `/pages/shop/shop?id=${order.value.shopId}` })
  }
}

function goPickup() {
  uni.navigateTo({ url: `/pages/order/pickup?id=${orderId.value}` })
}

function goReview() {
  uni.navigateTo({ url: `/pages/review/create?orderId=${orderId.value}` })
}

async function goPay() {
  try {
    await payOrder(orderId.value, { payMethod: 'WECHAT' })
    uni.showToast({ title: '支付成功', icon: 'success' })
    fetchDetail()
  } catch (e) {
    console.error('支付失败', e)
  }
}

async function handleCancel() {
  try {
    await uni.showModal({ title: '提示', content: '确认取消该订单？' })
    await cancelOrder(orderId.value)
    uni.showToast({ title: '已取消', icon: 'success' })
    fetchDetail()
  } catch (e) {
    // 用户取消或接口失败
  }
}

async function handleConfirm() {
  try {
    await uni.showModal({ title: '提示', content: '确认已取到餐？' })
    await confirmOrder(orderId.value)
    uni.showToast({ title: '已确认', icon: 'success' })
    fetchDetail()
  } catch (e) {
    // 用户取消或接口失败
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.detail-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: calc(env(safe-area-inset-bottom) + 140rpx);
}

/* 状态卡 */
.status-card {
  padding: 50rpx 30rpx 40rpx;
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  color: #fff;
}

.status-text {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
}

.status-desc {
  display: block;
  font-size: 26rpx;
  margin-top: 10rpx;
  opacity: 0.9;
}

.status-card.bg-CANCELLED {
  background: linear-gradient(125deg, #999, #bbb);
}

.status-card.bg-COMPLETED {
  background: linear-gradient(125deg, #52c41a, #95de64);
}

/* 地址 */
.address-card {
  display: flex;
  align-items: center;
  background: #fff;
  margin: 16rpx 24rpx;
  border-radius: 12rpx;
  padding: 24rpx;
}

.addr-icon {
  width: 60rpx;
  flex-shrink: 0;
}

.addr-info {
  flex: 1;
}

.addr-row {
  display: flex;
  margin-bottom: 8rpx;
}

.addr-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-right: 24rpx;
}

.addr-phone {
  font-size: 28rpx;
  color: #666;
}

.addr-detail {
  font-size: 26rpx;
  color: #666;
}

/* 商家区块 */
.shop-block {
  background: #fff;
  margin: 0 24rpx 16rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.shop-bar {
  display: flex;
  align-items: center;
  padding: 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.shop-logo {
  width: 44rpx;
  height: 44rpx;
  border-radius: 8rpx;
  margin-right: 12rpx;
}

.shop-name {
  flex: 1;
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.goods-list {
  padding: 8rpx 24rpx;
}

.goods-item {
  display: flex;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f9f9f9;

  &:last-child {
    border-bottom: none;
  }
}

.goods-img {
  width: 96rpx;
  height: 96rpx;
  border-radius: 8rpx;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  overflow: hidden;
}

.goods-name {
  font-size: 28rpx;
  color: #333;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}

.goods-specs {
  font-size: 22rpx;
  color: #999;
  margin-top: 6rpx;
}

.goods-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
}

.goods-price {
  font-size: 28rpx;
  color: #333;
}

.goods-qty {
  font-size: 22rpx;
  color: #999;
  margin-top: 6rpx;
}

.price-summary {
  padding: 16rpx 24rpx 24rpx;
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: 8rpx 0;
}

.price-label {
  font-size: 26rpx;
  color: #666;
}

.price-value {
  font-size: 26rpx;
  color: #333;

  &.discount {
    color: #ec664c;
  }

  &.total {
    font-size: 32rpx;
    font-weight: 700;
    color: #ec664c;
  }
}

.total-row {
  margin-top: 8rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

/* 订单信息 */
.info-block {
  background: #fff;
  margin: 0 24rpx;
  border-radius: 12rpx;
  padding: 8rpx 24rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 18rpx 0;
  border-bottom: 1rpx solid #f9f9f9;

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 26rpx;
  color: #666;
  flex-shrink: 0;
}

.info-value {
  font-size: 26rpx;
  color: #333;
  text-align: right;
  margin-left: 30rpx;
  word-break: break-all;

  &.pickup-code {
    color: #ec664c;
    font-size: 32rpx;
    font-weight: 700;
    letter-spacing: 4rpx;
  }
}

/* 底部 */
.footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 16rpx;
  background: #fff;
  padding: 16rpx 24rpx;
  padding-bottom: calc(env(safe-area-inset-bottom) + 16rpx);
  border-top: 1rpx solid #eee;
  z-index: 100;
}

.footer-btn {
  font-size: 26rpx;
  color: #666;
  border: 2rpx solid #ddd;
  border-radius: 36rpx;
  padding: 12rpx 36rpx;
  text-align: center;

  &.primary {
    background: linear-gradient(125deg, #ec684e, #ff9d5a);
    color: #fff;
    border-color: transparent;
  }
}
</style>
