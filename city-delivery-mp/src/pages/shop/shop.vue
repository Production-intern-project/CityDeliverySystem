<template>
  <view class="shop-page">
    <!-- 顶部店铺信息 -->
    <scroll-view scroll-y class="page-scroll" :style="{ height: scrollHeight }" @scroll="onPageScroll">
      <!-- 店铺头部 -->
      <view class="shop-header">
        <view class="top-shop-info">
          <view class="shop-top-row">
            <image class="shop-logo" :src="shop.logoUrl" mode="aspectFill" />
            <view class="shop-des">
              <view class="shop-name-row">
                <text class="shop-name">{{ shop.shopName }}</text>
              </view>
              <view class="shop-tip" v-if="shop.monthlySales || shop.avgMealTime || shop.deliveryFee !== undefined">
                <view class="tip-item" v-if="shop.monthlySales">
                  <text class="tip-label">人气值</text>
                  <text class="tip-val">{{ shop.monthlySales }}</text>
                </view>
                <view class="tip-item" v-if="shop.avgMealTime">
                  <text class="tip-label">出餐时长</text>
                  <text class="tip-val">{{ shop.avgMealTime }}分钟</text>
                </view>
                <view class="tip-item">
                  <text class="tip-label">配送费</text>
                  <text class="tip-val">{{ shop.deliveryFee === 0 ? '免配送' : '¥' + (shop.deliveryFee / 100) }}</text>
                </view>
              </view>
              <view class="activity-tags" v-if="shop.activities && shop.activities.length">
                <text v-for="(act, idx) in shop.activities" :key="idx" class="act-tag">{{ act }}</text>
              </view>
              <view class="shop-desc" v-if="shop.description">{{ shop.description }}</view>
            </view>
          </view>
        </view>
      </view>

      <view class="header-bottom-bg" />

      <!-- Tab 导航 -->
      <view class="nav-tabs" :style="{ top: navTop }">
        <view
          class="nav-tab"
          :class="{ active: tabId === 0 }"
          @tap="switchTab(0)"
        >点餐</view>
        <view
          class="nav-tab"
          :class="{ active: tabId === 1 }"
          @tap="switchTab(1)"
        >评价</view>
        <view
          class="nav-tab"
          :class="{ active: tabId === 2 }"
          @tap="switchTab(2)"
        >商家</view>
      </view>

      <!-- 点餐面板：左分类 + 右列表 -->
      <view v-if="tabId === 0" class="menu-panel">
        <!-- 左侧分类 -->
        <scroll-view
          class="category-scroll"
          scroll-y
          :scroll-into-view="leftToView"
          scroll-with-animation
          :style="{ height: menuHeight }"
        >
          <view
            v-for="cat in categories"
            :key="cat.id"
            :id="'cat-' + cat.id"
            class="category-item"
            :class="{ active: activeCategoryId === cat.id }"
            @tap="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </view>
        </scroll-view>

        <!-- 右侧菜品列表 -->
        <scroll-view
          class="dish-list-scroll"
          scroll-y
          :scroll-into-view="rightToView"
          :scroll-top="rightScrollTop"
          scroll-with-animation
          :style="{ height: menuHeight }"
          @scroll="onDishScroll"
        >
          <view v-for="cat in categories" :key="cat.id">
            <!-- 分类标题 -->
            <view :id="'dish-cat-' + cat.id" class="dish-category-title">
              {{ cat.name }}
            </view>
            <!-- 菜品条目 -->
            <view
              v-for="dish in getDishesByCategory(cat.id)"
              :key="dish.id"
              class="dish-item"
              @tap="showDishDetail(dish)"
            >
              <view class="dish-icon-wrap">
                <image class="dish-icon" :src="dish.imageUrl" mode="aspectFill" lazy-load />
              </view>
              <view class="dish-info">
                <text class="dish-name">{{ dish.name }}</text>
                <text class="dish-desc" v-if="dish.description">{{ dish.description }}</text>
                <text class="dish-monthly" v-if="dish.monthlySales">月售{{ dish.monthlySales }}</text>
                <view class="dish-price-row">
                  <view class="dish-price">
                    <text class="rmb">¥</text>
                    <text class="price-num">{{ (dish.price / 100).toFixed(2) }}</text>
                    <text v-if="dish.originalPrice && dish.originalPrice > dish.price" class="origin-price">¥{{ (dish.originalPrice / 100).toFixed(2) }}</text>
                  </view>
                  <view class="dish-actions">
                    <view
                      v-if="cartStore.getItemQuantity(shopId, dish.id) > 0"
                      class="btn-sub"
                      @tap.stop="reduceDish(dish)"
                    >
                      <text class="action-text">-</text>
                    </view>
                    <text v-if="cartStore.getItemQuantity(shopId, dish.id) > 0" class="dish-qty">
                      {{ cartStore.getItemQuantity(shopId, dish.id) }}
                    </text>
                    <view
                      class="btn-add"
                      @tap.stop="addDish(dish)"
                    >
                      <text class="action-text">+</text>
                    </view>
                  </view>
                </view>
              </view>
            </view>
          </view>
          <!-- 底部留白 -->
          <view style="height: 140rpx;" />
        </scroll-view>
      </view>

      <!-- 评价面板 -->
      <view v-if="tabId === 1" class="review-panel">
        <view v-if="reviews.length === 0" class="review-empty">
          <text class="empty-text">暂无评价，去下单抢沙发</text>
        </view>
        <view v-for="review in reviews" :key="review.id" class="review-item">
          <view class="review-header">
            <image class="review-avatar" :src="review.avatarUrl || '/static/images/touxiang_01.png'" mode="aspectFill" />
            <view class="review-user">
              <text class="review-nickname">{{ review.nickname || '匿名用户' }}</text>
              <view class="review-stars">
                <uni-icons v-for="s in 5" :key="s" :type="s <= review.score ? 'star-filled' : 'star'" size="14" color="#ec664c" />
              </view>
            </view>
            <text class="review-time">{{ review.createTime }}</text>
          </view>
          <text class="review-content" v-if="review.content">{{ review.content }}</text>
          <view class="review-reply" v-if="review.reply">
            <text class="reply-label">商家回复：</text>
            <text>{{ review.reply }}</text>
          </view>
        </view>
        <view style="height: 200rpx;" />
      </view>

      <!-- 商家信息面板 -->
      <view v-if="tabId === 2" class="info-panel">
        <view class="info-photos" v-if="shop.shopPhotoUrl">
          <image class="info-photo" :src="shop.shopPhotoUrl" mode="aspectFill" @tap="previewImage(shop.shopPhotoUrl)" />
          <image v-if="shop.indoorPhotoUrl" class="info-photo" :src="shop.indoorPhotoUrl" mode="aspectFill" @tap="previewImage(shop.indoorPhotoUrl)" />
        </view>
        <view class="info-list">
          <view class="info-row" v-if="shop.phone">
            <text class="info-label">店铺电话</text>
            <text class="info-value">{{ shop.phone }}</text>
          </view>
          <view class="info-row" v-if="shop.address">
            <text class="info-label">店铺地址</text>
            <text class="info-value">{{ shop.address }}</text>
          </view>
          <view class="info-row" v-if="shop.businessHours">
            <text class="info-label">营业时间</text>
            <text class="info-value">{{ shop.businessHours }}</text>
          </view>
        </view>
        <view style="height: 200rpx;" />
      </view>
    </scroll-view>

    <!-- 底部购物车栏 -->
    <view v-if="tabId === 0" class="shop-footer">
      <view class="footer-inner">
        <view class="cart-info" @tap="showCartPopup = true">
          <view class="cart-icon-wrap">
            <image class="cart-icon" src="/static/images/zxl-cart.png" mode="aspectFit" />
            <view v-if="cartStore.currentCount > 0" class="cart-badge">
              {{ cartStore.currentCount > 99 ? '...' : cartStore.currentCount }}
            </view>
          </view>
          <view class="cart-price-area">
            <view v-if="cartStore.currentTotal > 0" class="has-price">
              <text class="rmb">¥</text>
              <text class="total-price">{{ (cartStore.currentTotal / 100).toFixed(2) }}</text>
            </view>
            <text v-else class="no-price">未选购商品</text>
            <text v-if="shop.deliveryFee > 0" class="delivery-fee">另需配送费¥{{ (shop.deliveryFee / 100).toFixed(2) }}</text>
          </view>
        </view>
        <view
          v-if="cartStore.currentCount > 0"
          class="btn-checkout"
          @tap="goCheckout"
        >去结算</view>
        <view v-else class="btn-checkout disabled">去结算</view>
      </view>
    </view>

    <!-- 购物车弹出层 -->
    <view v-if="showCartPopup" class="cart-popup-mask" @tap="showCartPopup = false" />
    <view v-if="showCartPopup" class="cart-popup">
      <view class="cart-popup-header">
        <text class="cart-popup-title">已选商品</text>
        <view class="cart-clear" @tap="cartStore.clearShop(shopId)">
          <uni-icons type="trash" size="16" color="#999" />
          <text>清空</text>
        </view>
      </view>
      <scroll-view scroll-y class="cart-popup-list" style="max-height: 600rpx;">
        <view v-for="item in cartStore.currentItems" :key="item.dishId" class="cart-popup-item">
          <text class="cart-item-name">{{ item.name }}</text>
          <text class="cart-item-price">¥{{ (item.price * item.quantity / 100).toFixed(2) }}</text>
          <view class="cart-item-actions">
            <view class="btn-sub" @tap.stop="cartStore.reduceItem(shopId, item.dishId, item.specsKey)">
              <text class="action-text">-</text>
            </view>
            <text class="cart-item-qty">{{ item.quantity }}</text>
            <view class="btn-add" @tap.stop="cartStore.addItem(shopId, shop.shopName, shop.logoUrl, item)">
              <text class="action-text">+</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useCartStore } from '@/store'
import { getShopDetail, getShopCategories, getDishList, getShopReviews } from '@/api/shop'

const cartStore = useCartStore()

// ---- 参数 ----
const shopId = ref(null)

// ---- 状态 ----
const shop = ref({})
const categories = ref([])
const dishesMap = ref({}) // categoryId -> dishes[]
const reviews = ref([])
const tabId = ref(0)
const activeCategoryId = ref(null)
const leftToView = ref('')
const rightToView = ref('')
const rightScrollTop = ref(0)
const showCartPopup = ref(false)
const scrollHeight = ref('100vh')
const menuHeight = ref('calc(100vh - 400rpx)')
const navTop = ref('0')

// ---- 生命周期 ----
onLoad((options) => {
  shopId.value = parseInt(options.id)
  // 计算高度
  const sysInfo = uni.getSystemInfoSync()
  scrollHeight.value = sysInfo.windowHeight + 'px'
  menuHeight.value = (sysInfo.windowHeight - 200) + 'px'
  navTop.value = (sysInfo.statusBarHeight + 44) + 'px'

  fetchShopData()
})

// ---- 数据获取 ----
async function fetchShopData() {
  try {
    // 并行请求
    const [shopRes, catRes] = await Promise.all([
      getShopDetail(shopId.value),
      getShopCategories(shopId.value)
    ])
    shop.value = shopRes.data || {}
    categories.value = catRes.data || []

    // 设置动态导航栏标题
    uni.setNavigationBarTitle({ title: shop.value.shopName || '商家详情' })

    // 加载第一个分类的菜品
    if (categories.value.length > 0) {
      activeCategoryId.value = categories.value[0].id
      leftToView.value = 'cat-' + categories.value[0].id
      rightToView.value = 'dish-cat-' + categories.value[0].id
      // 预加载所有分类菜品
      for (const cat of categories.value) {
        fetchDishes(cat.id)
      }
    }
  } catch (e) {
    console.error('获取商家信息失败', e)
  }
}

function fetchDishes(categoryId) {
  getDishList(shopId.value, { categoryId }).then(res => {
    dishesMap.value[categoryId] = res.data || []
  }).catch(() => {})
}

function fetchReviews() {
  getShopReviews(shopId.value, { page: 1, size: 20 }).then(res => {
    reviews.value = res.data?.records || res.data || []
  }).catch(() => {})
}

/**
 * 切换 Tab：切到"评价"时懒加载评价数据
 */
function switchTab(idx) {
  tabId.value = idx
  if (idx === 1 && reviews.value.length === 0) {
    fetchReviews()
  }
}

// ---- 计算属性 ----
function getDishesByCategory(categoryId) {
  return dishesMap.value[categoryId] || []
}

// ---- 交互 ----
function selectCategory(catId) {
  activeCategoryId.value = catId
  leftToView.value = 'cat-' + catId
  rightToView.value = 'dish-cat-' + catId
}

function onDishScroll(e) {
  // 简单的滚动联动：根据滚动位置切换左侧分类高亮
  // 实际项目中应使用更精确的 IntersectionObserver
}

function onPageScroll(e) {
  // 导航栏吸顶效果
}

function addDish(dish) {
  cartStore.addItem(shopId.value, shop.value.shopName, shop.value.logoUrl, {
    dishId: dish.id,
    name: dish.name,
    image: dish.imageUrl,
    price: dish.price,
    categoryId: activeCategoryId.value,
    specs: []
  })
  // 小震动反馈
  uni.vibrateShort({ type: 'light' })
}

function reduceDish(dish) {
  cartStore.reduceItem(shopId.value, dish.id)
}

function showDishDetail(dish) {
  // TODO: 弹出菜品详情弹窗（规格选择等）
  addDish(dish)
}

function goCheckout() {
  if (cartStore.currentCount === 0) return
  uni.navigateTo({
    url: `/pages/cart/cart?shopId=${shopId.value}`
  })
}

function previewImage(url) {
  uni.previewImage({ urls: [url] })
}
</script>

<style lang="scss" scoped>
page {
  background: #fff;
}

.shop-page {
  height: 100vh;
  position: relative;
  background: #fff;
}

.page-scroll {
  height: 100vh;
}

/* 店铺头部 */
.shop-header {
  background: #f7f8fa;
  padding: 24rpx 30rpx 0;
}

.top-shop-info {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
}

.shop-top-row {
  display: flex;
}

.shop-logo {
  width: 116rpx;
  height: 116rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  margin-right: 20rpx;
}

.shop-des {
  flex: 1;
  overflow: hidden;
}

.shop-name-row {
  margin-bottom: 10rpx;
}

.shop-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
}

.shop-tip {
  display: flex;
  margin-bottom: 8rpx;
}

.tip-item {
  display: flex;
  align-items: center;
  margin-right: 20rpx;
  font-size: 22rpx;
}

.tip-label {
  color: #ec664c;
  margin-right: 8rpx;
}

.tip-val {
  color: #333;
}

.activity-tags {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 8rpx;
}

.act-tag {
  font-size: 20rpx;
  color: #ec664c;
  background: #fff1ed;
  border-radius: 4rpx;
  padding: 4rpx 10rpx;
  margin-right: 8rpx;
  position: relative;
}

.shop-desc {
  font-size: 24rpx;
  color: #666;
  line-height: 30rpx;
  margin-top: 8rpx;
}

.header-bottom-bg {
  height: 20rpx;
  background: linear-gradient(180deg, #f7f8fa, #fff);
}

/* Tab 导航 */
.nav-tabs {
  display: flex;
  align-items: center;
  height: 84rpx;
  padding: 0 30rpx;
  background: #fff;
  position: sticky;
  top: 0;
  z-index: 10;
  border-bottom: 1rpx solid #f5f5f5;
}

.nav-tab {
  font-size: 30rpx;
  color: #333;
  margin-right: 60rpx;
  position: relative;
  height: 84rpx;
  line-height: 84rpx;

  &.active {
    font-weight: 700;
    color: #333;

    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 4rpx;
      background: #ec664c;
      border-radius: 2rpx;
    }
  }
}

/* 点餐面板 */
.menu-panel {
  display: flex;
  background: #f6f6f6;
}

.category-scroll {
  width: 168rpx;
  flex-shrink: 0;
  background: #f6f6f6;
}

.category-item {
  font-size: 26rpx;
  color: #333;
  padding: 36rpx 24rpx;
  text-align: left;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;

  &.active {
    background: #fff;
    color: #333;
    font-weight: 600;
  }
}

.dish-list-scroll {
  flex: 1;
  background: #fff;
}

.dish-category-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  padding: 32rpx 24rpx 16rpx;
}

.dish-item {
  display: flex;
  padding: 0 24rpx 28rpx 16rpx;
}

.dish-icon-wrap {
  margin-right: 16rpx;
  flex-shrink: 0;
}

.dish-icon {
  width: 180rpx;
  height: 180rpx;
  border-radius: 10rpx;
}

.dish-info {
  flex: 1;
  overflow: hidden;
}

.dish-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  word-break: break-all;
}

.dish-desc {
  font-size: 22rpx;
  color: #999;
  margin-top: 4rpx;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}

.dish-monthly {
  font-size: 22rpx;
  color: #666;
  margin-top: 8rpx;
}

.dish-price-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: 12rpx;
}

.dish-price {
  display: flex;
  align-items: baseline;
}

.rmb {
  font-size: 22rpx;
  color: #ec664c;
}

.price-num {
  font-size: 32rpx;
  font-weight: 600;
  color: #ec664c;
  margin-right: 8rpx;
}

.origin-price {
  font-size: 22rpx;
  color: #999;
  text-decoration: line-through;
}

.dish-actions {
  display: flex;
  align-items: center;
}

.dish-qty {
  font-size: 28rpx;
  color: #333;
  min-width: 44rpx;
  text-align: center;
}

.btn-sub, .btn-add {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-sub {
  border: 2rpx solid #ec664c;
}

.btn-add {
  background: #ec664c;
}

.action-text {
  font-size: 28rpx;
  line-height: 36rpx;
  text-align: center;
  width: 40rpx;
  height: 40rpx;
}

.btn-sub .action-text {
  color: #ec664c;
}

.btn-add .action-text {
  color: #fff;
}

/* 评价面板 */
.review-panel {
  padding: 20rpx 30rpx;
}

.review-empty {
  text-align: center;
  padding: 100rpx 0;
}

.empty-text {
  color: #999;
  font-size: 28rpx;
}

.review-item {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.review-header {
  display: flex;
  align-items: center;
}

.review-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  margin-right: 16rpx;
}

.review-user {
  flex: 1;
}

.review-nickname {
  font-size: 24rpx;
  color: #333;
}

.review-stars {
  margin-top: 4rpx;
}

.review-time {
  font-size: 22rpx;
  color: #999;
}

.review-content {
  font-size: 26rpx;
  color: #666;
  margin-top: 12rpx;
  line-height: 1.6;
}

.review-reply {
  background: #f8f8f8;
  padding: 12rpx 16rpx;
  margin-top: 10rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #333;
}

.reply-label {
  color: #ec664c;
}

/* 商家信息面板 */
.info-panel {
  padding: 0;
}

.info-photos {
  display: flex;
  padding: 24rpx 30rpx;
}

.info-photo {
  flex: 1;
  height: 200rpx;
  border-radius: 10rpx;
  margin: 0 8rpx;
  background: #f5f5f5;
}

.info-list {
  border-top: 16rpx solid #f4f4f4;
}

.info-row {
  display: flex;
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
  font-size: 28rpx;
}

.info-label {
  width: 150rpx;
  flex-shrink: 0;
  color: #333;
}

.info-value {
  flex: 1;
  text-align: right;
  color: #999;
}

/* 底部购物车栏 */
.shop-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #fff;
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 9999;
  border-top: 1rpx solid #ededed;
}

.footer-inner {
  display: flex;
  align-items: center;
  height: 100rpx;
  padding: 0 24rpx;
}

.cart-info {
  flex: 1;
  display: flex;
  align-items: center;
}

.cart-icon-wrap {
  width: 80rpx;
  height: 80rpx;
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  margin-right: 16rpx;
}

.cart-icon {
  width: 44rpx;
  height: 44rpx;
}

.cart-badge {
  position: absolute;
  top: -4rpx;
  right: -8rpx;
  min-width: 32rpx;
  height: 32rpx;
  background: #ff5733;
  color: #fff;
  font-size: 20rpx;
  text-align: center;
  line-height: 32rpx;
  border-radius: 50%;
  border: 2rpx solid #fff;
  padding: 0 6rpx;
}

.cart-price-area {
  display: flex;
  flex-direction: column;
}

.has-price {
  display: flex;
  align-items: baseline;
  color: #ec664c;
  font-size: 34rpx;
  font-weight: 700;
}

.no-price {
  color: #333;
  font-size: 24rpx;
  font-weight: 600;
}

.total-price {
  font-size: 34rpx;
  font-weight: 700;
}

.delivery-fee {
  color: #999;
  font-size: 20rpx;
}

.btn-checkout {
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  border-radius: 36rpx;
  color: #fff;
  font-size: 30rpx;
  font-weight: 600;
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  width: 200rpx;
  margin-left: 16rpx;

  &.disabled {
    background: #ddd;
  }
}

/* 购物车弹出层 */
.cart-popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 9998;
}

.cart-popup {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  z-index: 9999;
  padding-bottom: calc(env(safe-area-inset-bottom) + 20rpx);
}

.cart-popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.cart-popup-title {
  font-size: 28rpx;
  color: #333;
}

.cart-clear {
  display: flex;
  align-items: center;
  font-size: 24rpx;
  color: #999;
}

.cart-popup-item {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #f9f9f9;
}

.cart-item-name {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.cart-item-price {
  color: #ec664c;
  font-size: 28rpx;
  margin: 0 16rpx;
}

.cart-item-actions {
  display: flex;
  align-items: center;
}

.cart-item-qty {
  font-size: 28rpx;
  min-width: 44rpx;
  text-align: center;
  color: #333;
}
</style>
