<template>
  <view class="edit-page">
    <view class="form-card">
      <!-- 联系人 -->
      <view class="form-row">
        <text class="form-label">联系人</text>
        <input class="form-input" v-model="form.contactName" placeholder="请填写收货人姓名" maxlength="20" />
      </view>
      <view class="form-row">
        <text class="form-label">手机号</text>
        <input
          class="form-input"
          v-model="form.contactPhone"
          type="number"
          placeholder="请填写收货人手机号"
          maxlength="11"
        />
      </view>

      <!-- 楼栋选择 -->
      <view class="form-row" @tap="showBuildingPicker = true">
        <text class="form-label">所在楼栋</text>
        <view class="form-value-row">
          <text :class="['form-value', { placeholder: !selectedBuildingName }]">
            {{ selectedBuildingName || '请选择楼栋' }}
          </text>
          <uni-icons type="right" size="14" color="#999" />
        </view>
      </view>

      <!-- 楼层、房间 -->
      <view class="form-row">
        <text class="form-label">楼层</text>
        <input class="form-input" v-model="form.floor" placeholder="如 3" maxlength="6" />
      </view>
      <view class="form-row">
        <text class="form-label">门牌号</text>
        <input class="form-input" v-model="form.room" placeholder="如 302" maxlength="20" />
      </view>
      <view class="form-row">
        <text class="form-label">详细地址</text>
        <input
          class="form-input"
          v-model="form.detail"
          placeholder="补充说明（选填）"
          maxlength="50"
        />
      </view>
    </view>

    <!-- 默认地址开关 -->
    <view class="switch-row">
      <text class="switch-label">设为默认地址</text>
      <switch :checked="form.isDefault" color="#ec664c" @change="form.isDefault = $event.detail.value" />
    </view>

    <view v-if="isEdit" class="delete-btn" @tap="handleDelete">删除地址</view>

    <!-- 底部保存 -->
    <view class="footer">
      <view class="save-btn" :class="{ disabled: saving }" @tap="handleSave">
        {{ saving ? '保存中...' : '保存' }}
      </view>
    </view>

    <!-- 楼栋选择弹窗 -->
    <view v-if="showBuildingPicker" class="picker-mask" @tap="showBuildingPicker = false" />
    <view v-if="showBuildingPicker" class="picker">
      <view class="picker-header">
        <text class="picker-title">选择楼栋</text>
        <text class="picker-close" @tap="showBuildingPicker = false">×</text>
      </view>
      <scroll-view scroll-y class="picker-list">
        <view v-if="!buildings.length" class="picker-empty">暂无楼栋数据</view>
        <view
          v-for="b in buildings"
          :key="b.id"
          class="picker-item"
          :class="{ active: form.buildingId === b.id }"
          @tap="selectBuilding(b)"
        >
          <text class="picker-item-name">{{ b.name }}</text>
          <text class="picker-item-area" v-if="b.areaName">{{ b.areaName }}</text>
          <uni-icons
            v-if="form.buildingId === b.id"
            type="checkmarkempty"
            size="18"
            color="#ec664c"
          />
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  getAddressDetail,
  addAddress,
  updateAddress,
  deleteAddress,
  getBuildingList
} from '@/api/address'

const addressId = ref(null)
const isEdit = computed(() => !!addressId.value)
const saving = ref(false)

const form = ref({
  contactName: '',
  contactPhone: '',
  buildingId: null,
  building: '',
  floor: '',
  room: '',
  detail: '',
  isDefault: false
})

const buildings = ref([])
const showBuildingPicker = ref(false)

const selectedBuildingName = computed(() => {
  const b = buildings.value.find(x => x.id === form.value.buildingId)
  return b ? b.name : form.value.building
})

onLoad(async (options) => {
  if (options.id) {
    addressId.value = parseInt(options.id)
    await fetchDetail()
  }
  await fetchBuildings()
})

async function fetchDetail() {
  try {
    const res = await getAddressDetail(addressId.value)
    Object.assign(form.value, res.data || {})
  } catch (e) {
    console.error('获取地址详情失败', e)
  }
}

async function fetchBuildings() {
  try {
    const res = await getBuildingList()
    buildings.value = res.data || []
  } catch (e) {
    console.error('获取楼栋列表失败', e)
  }
}

function selectBuilding(b) {
  form.value.buildingId = b.id
  form.value.building = b.name
  showBuildingPicker.value = false
}

function validate() {
  if (!form.value.contactName.trim()) {
    uni.showToast({ title: '请填写联系人', icon: 'none' })
    return false
  }
  if (!/^1\d{10}$/.test(form.value.contactPhone)) {
    uni.showToast({ title: '请填写正确的手机号', icon: 'none' })
    return false
  }
  if (!form.value.buildingId) {
    uni.showToast({ title: '请选择楼栋', icon: 'none' })
    return false
  }
  return true
}

async function handleSave() {
  if (saving.value) return
  if (!validate()) return

  saving.value = true
  try {
    const payload = {
      contactName: form.value.contactName.trim(),
      contactPhone: form.value.contactPhone,
      buildingId: form.value.buildingId,
      building: form.value.building,
      floor: form.value.floor,
      room: form.value.room,
      detail: form.value.detail,
      isDefault: form.value.isDefault
    }
    if (isEdit.value) {
      await updateAddress(addressId.value, payload)
    } else {
      await addAddress(payload)
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 600)
  } catch (e) {
    console.error('保存地址失败', e)
  } finally {
    saving.value = false
  }
}

async function handleDelete() {
  try {
    await uni.showModal({ title: '提示', content: '确认删除该地址？' })
    await deleteAddress(addressId.value)
    uni.showToast({ title: '已删除', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 600)
  } catch (e) {
    // 用户取消或删除失败
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f7f8fa;
}

.edit-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding: 24rpx;
  padding-bottom: calc(env(safe-area-inset-bottom) + 160rpx);
}

.form-card {
  background: #fff;
  border-radius: 12rpx;
  padding: 0 24rpx;
}

.form-row {
  display: flex;
  align-items: center;
  padding: 28rpx 0;
  border-bottom: 1rpx solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.form-label {
  width: 160rpx;
  flex-shrink: 0;
  font-size: 28rpx;
  color: #333;
}

.form-input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.form-value-row {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.form-value {
  flex: 1;
  font-size: 28rpx;
  color: #333;

  &.placeholder {
    color: #bbb;
  }
}

/* 默认开关 */
.switch-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  margin-top: 16rpx;
  padding: 24rpx;
}

.switch-label {
  font-size: 28rpx;
  color: #333;
}

.delete-btn {
  text-align: center;
  margin-top: 32rpx;
  font-size: 28rpx;
  color: #ec664c;
  padding: 24rpx;
  background: #fff;
  border-radius: 12rpx;
}

/* 底部保存 */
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

.save-btn {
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

/* 楼栋选择器 */
.picker-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 200;
}

.picker {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  z-index: 201;
  padding-bottom: env(safe-area-inset-bottom);
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}

.picker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.picker-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.picker-close {
  font-size: 44rpx;
  color: #999;
  padding: 0 8rpx;
  line-height: 1;
}

.picker-list {
  max-height: 60vh;
}

.picker-empty {
  text-align: center;
  color: #999;
  padding: 80rpx 0;
  font-size: 26rpx;
}

.picker-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #f9f9f9;

  &.active {
    background: #fff5f2;
  }
}

.picker-item-name {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.picker-item-area {
  font-size: 22rpx;
  color: #999;
  margin-right: 16rpx;
}
</style>
