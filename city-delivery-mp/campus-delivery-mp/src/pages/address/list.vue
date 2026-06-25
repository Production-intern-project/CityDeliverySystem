<template>
  <view class="addr-page">
    <view v-if="!addresses.length && !loading" class="empty">
      <image class="empty-img" src="/static/images/no_shops.png" mode="aspectFit" />
      <text class="empty-text">还没有收货地址</text>
      <view class="empty-btn" @tap="goEdit(null)">新增地址</view>
    </view>

    <view v-else class="addr-list">
      <view
        v-for="addr in addresses"
        :key="addr.id"
        class="addr-card"
        @tap="onSelect(addr)"
      >
        <view class="addr-main">
          <view class="addr-row">
            <text class="addr-name">{{ addr.contactName }}</text>
            <text class="addr-phone">{{ formatPhone(addr.contactPhone) }}</text>
            <text v-if="addr.isDefault" class="default-tag">默认</text>
          </view>
          <text class="addr-detail">{{ formatAddress(addr) }}</text>
        </view>
        <view class="addr-actions" @tap.stop>
          <view class="addr-action edit" @tap="goEdit(addr)">
            <uni-icons type="compose" size="18" color="#666" />
          </view>
          <view class="addr-action del" @tap="handleDelete(addr)">
            <uni-icons type="trash" size="18" color="#ec664c" />
          </view>
        </view>
      </view>
    </view>

    <!-- 底部新增 -->
    <view class="footer" v-if="addresses.length">
      <view class="add-btn" @tap="goEdit(null)">
        <uni-icons type="plusempty" size="18" color="#fff" />
        <text>新增收货地址</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow, onPullDownRefresh, onUnload } from '@dcloudio/uni-app'
import { getAddressList, deleteAddress } from '@/api/address'

const addresses = ref([])
const loading = ref(false)
const mode = ref('') // select 表示从下单页进入
const eventChannel = ref(null)

onLoad((options) => {
  mode.value = options.mode || ''
  if (mode.value === 'select') {
    eventChannel.value = getCurrentPages().slice(-1)[0].getOpenerEventChannel?.()
  }
})

onShow(() => {
  fetchList()
})

onPullDownRefresh(async () => {
  await fetchList()
  uni.stopPullDownRefresh()
})

async function fetchList() {
  loading.value = true
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
    // 默认地址置顶
    addresses.value.sort((a, b) => (b.isDefault ? 1 : 0) - (a.isDefault ? 1 : 0))
  } catch (e) {
    console.error('获取地址列表失败', e)
  } finally {
    loading.value = false
  }
}

function formatPhone(phone) {
  if (!phone) return ''
  const p = phone.toString()
  if (p.length === 11) return p.slice(0, 3) + '****' + p.slice(7)
  return p
}

function formatAddress(addr) {
  if (!addr) return ''
  return [addr.building, addr.floor ? addr.floor + '层' : '', addr.room, addr.detail].filter(Boolean).join(' ')
}

function goEdit(addr) {
  const id = addr ? addr.id : ''
  uni.navigateTo({ url: `/pages/address/edit${id ? '?id=' + id : ''}` })
}

function onSelect(addr) {
  if (mode.value !== 'select') return
  if (eventChannel.value && eventChannel.value.emit) {
    eventChannel.value.emit('selectAddress', addr)
  }
  uni.navigateBack()
}

async function handleDelete(addr) {
  try {
    await uni.showModal({
      title: '提示',
      content: `确认删除「${formatAddress(addr)}」？`
    })
    await deleteAddress(addr.id)
    uni.showToast({ title: '已删除', icon: 'success' })
    fetchList()
  } catch (e) {
    // 用户取消或删除失败
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.addr-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24rpx;
  padding-bottom: calc(env(safe-area-inset-bottom) + 160rpx);
}

.addr-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.addr-card {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
}

.addr-main {
  flex: 1;
  overflow: hidden;
}

.addr-row {
  display: flex;
  align-items: center;
  margin-bottom: 10rpx;
}

.addr-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-right: 20rpx;
}

.addr-phone {
  font-size: 28rpx;
  color: #666;
}

.default-tag {
  margin-left: 16rpx;
  background: #fff1ed;
  color: #ec664c;
  font-size: 20rpx;
  padding: 2rpx 10rpx;
  border-radius: 4rpx;
}

.addr-detail {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}

.addr-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-left: 16rpx;
}

.addr-action {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background: #f7f7f7;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 空状态 */
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.empty-img {
  width: 216rpx;
  height: 152rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
  margin-top: 20rpx;
}

.empty-btn {
  margin-top: 40rpx;
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  color: #fff;
  font-size: 28rpx;
  padding: 16rpx 60rpx;
  border-radius: 40rpx;
}

/* 底部新增按钮 */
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

.add-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(125deg, #ec684e, #ff9d5a);
  color: #fff;
  font-size: 30rpx;
  font-weight: 600;
  border-radius: 44rpx;
}
</style>
