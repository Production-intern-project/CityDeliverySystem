<template>
  <view class="review-page">
    <!-- 商家信息 -->
    <view class="shop-bar" v-if="order.shopName">
      <image class="shop-logo" :src="order.shopLogoUrl" mode="aspectFill" />
      <view class="shop-text">
        <text class="shop-name">{{ order.shopName }}</text>
        <text class="shop-tip">对本次用餐进行评价</text>
      </view>
    </view>

    <!-- 评分 -->
    <view class="block score-block">
      <text class="block-title">总体评分</text>
      <view class="star-row">
        <view
          v-for="s in 5"
          :key="s"
          class="star"
          @tap="score = s"
          @touchstart="hoverScore = s"
          @touchend="hoverScore = 0"
          @touchcancel="hoverScore = 0"
        >
          <uni-icons
            :type="(hoverScore || score) >= s ? 'star-filled' : 'star'"
            size="40"
            :color="(hoverScore || score) >= s ? '#ec664c' : '#ddd'"
          />
        </view>
      </view>
      <text class="score-text">{{ scoreText }}</text>

      <!-- 维度评分 -->
      <view class="dim-list">
        <view class="dim-row">
          <text class="dim-label">口味</text>
          <view class="dim-stars">
            <view
              v-for="s in 5"
              :key="s"
              @tap="dimScore.taste = s"
            >
              <uni-icons
                :type="dimScore.taste >= s ? 'star-filled' : 'star'"
                size="22"
                :color="dimScore.taste >= s ? '#fa8c16' : '#ddd'"
              />
            </view>
          </view>
        </view>
        <view class="dim-row">
          <text class="dim-label">包装</text>
          <view class="dim-stars">
            <view
              v-for="s in 5"
              :key="s"
              @tap="dimScore.package = s"
            >
              <uni-icons
                :type="dimScore.package >= s ? 'star-filled' : 'star'"
                size="22"
                :color="dimScore.package >= s ? '#fa8c16' : '#ddd'"
              />
            </view>
          </view>
        </view>
        <view class="dim-row">
          <text class="dim-label">配送</text>
          <view class="dim-stars">
            <view
              v-for="s in 5"
              :key="s"
              @tap="dimScore.delivery = s"
            >
              <uni-icons
                :type="dimScore.delivery >= s ? 'star-filled' : 'star'"
                size="22"
                :color="dimScore.delivery >= s ? '#fa8c16' : '#ddd'"
              />
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 评价内容 -->
    <view class="block content-block">
      <text class="block-title">写点评</text>
      <textarea
        class="content-textarea"
        v-model="content"
        placeholder="分享您的用餐体验，帮助其他同学做出选择～"
        maxlength="500"
        :auto-height="false"
      />
      <view class="content-counter">{{ content.length }}/500</view>

      <!-- 标签快选 -->
      <view class="tag-area">
        <text class="tag-title">快捷标签</text>
        <view class="tag-wrap">
          <text
            v-for="(tag, idx) in tagOptions"
            :key="idx"
            class="tag"
            :class="{ active: selectedTags.includes(tag) }"
            @tap="toggleTag(tag)"
          >{{ tag }}</text>
        </view>
      </view>

      <!-- 上传图片 -->
      <view class="upload-area">
        <text class="tag-title">添加图片（{{ imageList.length }}/6）</text>
        <view class="img-grid">
          <view v-for="(img, idx) in imageList" :key="idx" class="img-item">
            <image class="upload-img" :src="img" mode="aspectFill" @tap="previewImage(idx)" />
            <view class="img-del" @tap.stop="removeImage(idx)">×</view>
          </view>
          <view v-if="imageList.length < 6" class="img-add" @tap="chooseImage">
            <uni-icons type="camera" size="28" color="#bbb" />
            <text class="add-text">添加图片</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 匿名 -->
    <view class="block anon-block">
      <text class="anon-label">匿名评价</text>
      <switch :checked="anonymous" color="#ec664c" @change="anonymous = $event.detail.value" />
    </view>

    <!-- 底部提交 -->
    <view class="footer">
      <view class="submit-btn" :class="{ disabled: submitting }" @tap="handleSubmit">
        {{ submitting ? '提交中...' : '提交评价' }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createReview } from '@/api/review'
import { getOrderDetail } from '@/api/order'

const orderId = ref(null)
const order = ref({})
const score = ref(5)
const hoverScore = ref(0)
const dimScore = ref({ taste: 5, package: 5, delivery: 5 })
const content = ref('')
const selectedTags = ref([])
const imageList = ref([])
const anonymous = ref(false)
const submitting = ref(false)

const tagOptions = [
  '味道好', '分量足', '包装精美', '配送快',
  '性价比高', '环境干净', '服务热情', '会回购'
]

const scoreText = computed(() => {
  const map = { 1: '非常差', 2: '较差', 3: '一般', 4: '满意', 5: '非常满意' }
  return map[score.value] || ''
})

onLoad((options) => {
  orderId.value = parseInt(options.orderId)
  fetchOrder()
})

async function fetchOrder() {
  try {
    const res = await getOrderDetail(orderId.value)
    order.value = res.data || {}
    uni.setNavigationBarTitle({ title: order.value.shopName || '评价订单' })
  } catch (e) {
    console.error('获取订单信息失败', e)
  }
}

function toggleTag(tag) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx >= 0) {
    selectedTags.value.splice(idx, 1)
  } else {
    selectedTags.value.push(tag)
  }
}

function chooseImage() {
  uni.chooseImage({
    count: 6 - imageList.value.length,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      imageList.value.push(...res.tempFilePaths)
    }
  })
}

function removeImage(idx) {
  imageList.value.splice(idx, 1)
}

function previewImage(idx) {
  uni.previewImage({
    urls: imageList.value,
    current: imageList.value[idx]
  })
}

function validate() {
  if (score.value === 0) {
    uni.showToast({ title: '请选择评分', icon: 'none' })
    return false
  }
  if (content.value.trim().length < 5) {
    uni.showToast({ title: '至少写5个字哦', icon: 'none' })
    return false
  }
  return true
}

async function handleSubmit() {
  if (submitting.value) return
  if (!validate()) return

  submitting.value = true
  try {
    // 图片暂时走本地路径占位（TODO: 对接 OSS 上传）
    const images = await uploadImages()

    // 字段映射到后端 ReviewRequest:
    //   score → rating, content → comment,
    //   tasteScore → dishRating, deliveryScore → deliveryRating
    await createReview({
      orderId: orderId.value,
      rating: score.value,
      dishRating: dimScore.value.taste,
      deliveryRating: dimScore.value.delivery,
      comment: content.value.trim()
      // images / tags / anonymous / shopId 后端暂不支持，前端留作展示用
    })

    uni.showToast({ title: '评价成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 800)
  } catch (e) {
    console.error('提交评价失败', e)
  } finally {
    submitting.value = false
  }
}

/**
 * 上传图片到后端
 * TODO: 对接后端 /api/upload 后返回 URL 数组
 * 暂时返回本地路径作为占位
 */
async function uploadImages() {
  if (!imageList.value.length) return []
  const urls = []
  for (const path of imageList.value) {
    try {
      // 占位：实际项目中使用 uni.uploadFile 上传
      urls.push(path)
    } catch (e) {
      // 单张失败不阻塞
    }
  }
  return urls
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.review-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24rpx;
  padding-bottom: calc(env(safe-area-inset-bottom) + 160rpx);
}

/* 商家栏 */
.shop-bar {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.shop-logo {
  width: 80rpx;
  height: 80rpx;
  border-radius: 12rpx;
  margin-right: 16rpx;
}

.shop-text {
  flex: 1;
}

.shop-name {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.shop-tip {
  font-size: 24rpx;
  color: #999;
  margin-top: 6rpx;
}

/* 通用 block */
.block {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.block-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 20rpx;
}

/* 评分 */
.score-block {
  text-align: center;
}

.star-row {
  display: flex;
  justify-content: center;
  gap: 16rpx;
  margin-bottom: 12rpx;
}

.star {
  padding: 4rpx;
}

.score-text {
  font-size: 24rpx;
  color: #ec664c;
}

.dim-list {
  margin-top: 24rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid #f5f5f5;
}

.dim-row {
  display: flex;
  align-items: center;
  padding: 12rpx 0;
}

.dim-label {
  width: 100rpx;
  font-size: 26rpx;
  color: #666;
  text-align: left;
}

.dim-stars {
  display: flex;
  gap: 8rpx;
}

/* 评价内容 */
.content-textarea {
  width: 100%;
  height: 200rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  padding: 16rpx;
  box-sizing: border-box;
  background: #f9f9f9;
  border-radius: 8rpx;
}

.content-counter {
  text-align: right;
  font-size: 22rpx;
  color: #bbb;
  margin-top: 8rpx;
}

/* 标签 */
.tag-area {
  margin-top: 24rpx;
}

.tag-title {
  display: block;
  font-size: 26rpx;
  color: #333;
  margin-bottom: 16rpx;
}

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.tag {
  background: #f5f5f5;
  color: #666;
  font-size: 24rpx;
  padding: 12rpx 24rpx;
  border-radius: 24rpx;
  border: 2rpx solid transparent;

  &.active {
    background: #fff1ed;
    color: #ec664c;
    border-color: #ec664c;
  }
}

/* 图片上传 */
.upload-area {
  margin-top: 24rpx;
}

.img-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.img-item {
  position: relative;
  width: 160rpx;
  height: 160rpx;
}

.upload-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
}

.img-del {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  width: 36rpx;
  height: 36rpx;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  line-height: 1;
}

.img-add {
  width: 160rpx;
  height: 160rpx;
  background: #f5f5f5;
  border-radius: 8rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  border: 2rpx dashed #ddd;
}

.add-text {
  font-size: 22rpx;
  color: #999;
}

/* 匿名 */
.anon-block {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.anon-label {
  font-size: 28rpx;
  color: #333;
}

/* 底部 */
.footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16rpx 24rpx;
  padding-bottom: calc(env(safe-area-inset-bottom) + 16rpx);
  background: #fff;
  border-top: 1rpx solid #eee;
  z-index: 100;
}

.submit-btn {
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 44rpx;

  &.disabled {
    opacity: 0.6;
  }
}
</style>
