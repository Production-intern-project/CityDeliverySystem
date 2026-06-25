<template>
  <view class="product-page">
    <!-- 顶部搜索 -->
    <view class="search-bar">
      <view class="search-input-wrap">
        <uni-icons type="search" size="16" color="#999" />
        <input
          class="search-input"
          v-model="keyword"
          placeholder="搜索想吃的菜、商家"
          confirm-type="search"
          @confirm="doSearch"
        />
        <text v-if="keyword" class="clear-x" @tap="clearKeyword">×</text>
      </view>
    </view>

    <!-- 搜索历史 -->
    <view v-if="!submitted && historyList.length" class="history-block">
      <view class="block-header">
        <text class="block-title">历史搜索</text>
        <uni-icons type="trash" size="16" color="#999" @tap="clearHistory" />
      </view>
      <view class="tag-wrap">
        <text
          v-for="(h, idx) in historyList"
          :key="idx"
          class="history-tag"
          @tap="searchWith(h)"
        >{{ h }}</text>
      </view>
    </view>

    <!-- 热门推荐 -->
    <view v-if="!submitted" class="hot-block">
      <view class="block-header">
        <text class="block-title">🔥 热卖榜单</text>
      </view>

      <view v-if="hotLoading" class="loading">
        <uni-load-more status="loading" />
      </view>

      <view v-else-if="hotDishes.length" class="hot-list">
        <view
          v-for="(dish, idx) in hotDishes"
          :key="dish.id"
          class="hot-item"
          @tap="goShop(dish)"
        >
          <view class="rank-badge" :class="'rank-' + (idx + 1)">
            <text v-if="idx < 3" class="rank-text">{{ idx + 1 }}</text>
          </view>
          <image class="hot-img" :src="dish.imageUrl" mode="aspectFill" />
          <view class="hot-info">
            <text class="hot-name">{{ dish.name }}</text>
            <text class="hot-shop" v-if="dish.shopName">{{ dish.shopName }}</text>
            <view class="hot-meta">
              <text class="hot-sales" v-if="dish.monthlySales">月售{{ dish.monthlySales }}</text>
              <text class="hot-price">¥{{ (dish.price / 100).toFixed(2) }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-else class="empty">
        <text class="empty-text">暂无热卖数据</text>
      </view>
    </view>

    <!-- 搜索结果 -->
    <view v-if="submitted" class="result-block">
      <view v-if="resultLoading" class="loading">
        <uni-load-more status="loading" />
      </view>
      <template v-else>
        <view v-if="results.length" class="result-list">
          <view
            v-for="dish in results"
            :key="dish.id"
            class="result-item"
            @tap="goShop(dish)"
          >
            <image class="result-img" :src="dish.imageUrl" mode="aspectFill" />
            <view class="result-info">
              <text class="result-name">{{ dish.name }}</text>
              <text class="result-shop" v-if="dish.shopName">{{ dish.shopName }}</text>
              <view class="result-bottom">
                <text class="result-price">¥{{ (dish.price / 100).toFixed(2) }}</text>
                <text class="result-sales" v-if="dish.monthlySales">月售{{ dish.monthlySales }}</text>
              </view>
            </view>
          </view>
        </view>
        <view v-else class="empty">
          <text class="empty-text">没有找到「{{ submittedKeyword }}」相关结果</text>
        </view>
      </template>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { search } from '@/api/shop'

const HISTORY_KEY = 'searchHistory'

const keyword = ref('')
const submitted = ref(false)
const submittedKeyword = ref('')

const hotDishes = ref([])
const hotLoading = ref(false)

const results = ref([])
const resultLoading = ref(false)

const historyList = ref([])

onMounted(() => {
  loadHistory()
  fetchHot()
})

onShow(() => {
  loadHistory()
})

function loadHistory() {
  try {
    historyList.value = JSON.parse(uni.getStorageSync(HISTORY_KEY) || '[]')
  } catch {
    historyList.value = []
  }
}

function saveHistory(word) {
  let list = historyList.value.filter(h => h !== word)
  list.unshift(word)
  list = list.slice(0, 10)
  historyList.value = list
  uni.setStorageSync(HISTORY_KEY, JSON.stringify(list))
}

function clearHistory() {
  historyList.value = []
  uni.removeStorageSync(HISTORY_KEY)
}

function searchWith(word) {
  keyword.value = word
  doSearch()
}

function clearKeyword() {
  keyword.value = ''
  submitted.value = false
  results.value = []
}

function fetchHot() {
  hotLoading.value = true
  // 复用搜索接口取一个默认热卖词的结果作为榜单
  search('热卖').then(res => {
    hotDishes.value = res.data?.dishes || res.data?.records || res.data || []
  }).catch(() => {}).finally(() => {
    hotLoading.value = false
  })
}

function doSearch() {
  const word = keyword.value.trim()
  if (!word) {
    submitted.value = false
    return
  }
  submitted.value = true
  submittedKeyword.value = word
  saveHistory(word)

  resultLoading.value = true
  results.value = []
  search(word).then(res => {
    results.value = res.data?.dishes || res.data?.records || res.data || []
  }).catch(() => {}).finally(() => {
    resultLoading.value = false
  })
}

function goShop(dish) {
  if (dish.shopId) {
    uni.navigateTo({ url: `/pages/shop/shop?id=${dish.shopId}` })
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.product-page {
  min-height: 100vh;
  background: #f7f8fa;
}

/* 搜索栏 */
.search-bar {
  padding: 16rpx 24rpx;
  background: #fff;
  position: sticky;
  top: 0;
  z-index: 10;
}

.search-input-wrap {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 36rpx;
  padding: 0 24rpx;
  height: 72rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
  margin: 0 12rpx;
}

.clear-x {
  font-size: 36rpx;
  color: #999;
  padding: 0 8rpx;
}

/* 历史搜索 */
.history-block {
  background: #fff;
  margin-top: 16rpx;
  padding: 24rpx;
}

.block-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.block-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.history-tag {
  background: #f5f5f5;
  border-radius: 24rpx;
  padding: 10rpx 28rpx;
  font-size: 24rpx;
  color: #666;
}

/* 热卖榜 */
.hot-block {
  background: #fff;
  margin-top: 16rpx;
  padding: 24rpx;
}

.hot-list {
  display: flex;
  flex-direction: column;
}

.hot-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f9f9f9;

  &:last-child {
    border-bottom: none;
  }
}

.rank-badge {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: #ddd;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
  flex-shrink: 0;

  &.rank-1 {
    background: linear-gradient(125deg, #ff6b6b, #ff8e8e);
  }
  &.rank-2 {
    background: linear-gradient(125deg, #ffa940, #ffc069);
  }
  &.rank-3 {
    background: linear-gradient(125deg, #ffd43b, #ffe066);
  }
}

.rank-text {
  color: #fff;
  font-size: 24rpx;
  font-weight: 700;
}

.hot-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  margin-right: 16rpx;
}

.hot-info {
  flex: 1;
  overflow: hidden;
}

.hot-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}

.hot-shop {
  font-size: 22rpx;
  color: #999;
  margin-top: 6rpx;
}

.hot-meta {
  display: flex;
  align-items: baseline;
  margin-top: 12rpx;
  justify-content: space-between;
}

.hot-sales {
  font-size: 22rpx;
  color: #999;
}

.hot-price {
  font-size: 30rpx;
  font-weight: 700;
  color: #ec664c;
}

/* 搜索结果 */
.result-block {
  padding: 24rpx;
}

.result-list {
  background: #fff;
  border-radius: 12rpx;
  padding: 0 24rpx;
}

.result-item {
  display: flex;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f9f9f9;

  &:last-child {
    border-bottom: none;
  }
}

.result-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.result-info {
  flex: 1;
  overflow: hidden;
}

.result-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}

.result-shop {
  font-size: 22rpx;
  color: #999;
  margin-top: 6rpx;
}

.result-bottom {
  display: flex;
  align-items: baseline;
  margin-top: 12rpx;
  justify-content: space-between;
}

.result-price {
  font-size: 30rpx;
  font-weight: 700;
  color: #ec664c;
}

.result-sales {
  font-size: 22rpx;
  color: #999;
}

/* 公共 */
.loading {
  padding: 40rpx 0;
}

.empty {
  padding: 120rpx 0;
  text-align: center;
}

.empty-text {
  font-size: 26rpx;
  color: #999;
}
</style>
