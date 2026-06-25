<template>
  <view class="login-page">
    <view class="brand-area">
      <view class="brand-logo">
        <image class="logo-img" src="/static/images/icon_deliver.png" mode="aspectFit" />
      </view>
      <text class="brand-name">城市配送</text>
      <text class="brand-desc">智能配送 · 极速到达</text>
    </view>

    <view class="login-form">
      <view class="form-item">
        <uni-icons type="person" size="22" color="#999" />
        <input
          class="input"
          type="text"
          v-model="form.username"
          placeholder="请输入用户名"
          placeholder-class="placeholder"
          maxlength="20"
        />
      </view>
      <view class="form-item">
        <uni-icons type="locked" size="22" color="#999" />
        <input
          class="input"
          :type="showPwd ? 'text' : 'password'"
          v-model="form.password"
          placeholder="请输入密码"
          placeholder-class="placeholder"
          maxlength="32"
        />
        <uni-icons
          :type="showPwd ? 'eye' : 'eye-slash'"
          size="22"
          color="#999"
          class="pwd-toggle"
          @tap="showPwd = !showPwd"
        />
      </view>

      <button
        class="btn-login"
        :class="{ disabled: !canSubmit || loading }"
        :disabled="!canSubmit || loading"
        @tap="handleLogin"
      >
        <text v-if="!loading">登 录</text>
        <text v-else>登录中...</text>
      </button>

      <view class="login-tips">
        <text class="tip-text">测试账号：admin / admin123</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const form = ref({
  username: '',
  password: ''
})
const showPwd = ref(false)
const loading = ref(false)

const canSubmit = computed(() => {
  return form.value.username.trim().length > 0 && form.value.password.trim().length > 0
})

async function handleLogin() {
  if (!canSubmit.value || loading.value) return

  loading.value = true
  try {
    await userStore.login(form.value.username.trim(), form.value.password.trim())
    uni.showToast({ title: '登录成功', icon: 'success' })
    await userStore.fetchBuildings()
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 500)
  } catch (e) {
    console.error('登录失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 0;
}

.brand-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 180rpx;
  margin-bottom: 80rpx;
}

.brand-logo {
  width: 160rpx;
  height: 160rpx;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.2);
  margin-bottom: 30rpx;
}

.logo-img {
  width: 100rpx;
  height: 100rpx;
}

.brand-name {
  font-size: 52rpx;
  font-weight: 700;
  color: #fff;
  letter-spacing: 8rpx;
  margin-bottom: 16rpx;
}

.brand-desc {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.6);
}

.login-form {
  width: 630rpx;
  display: flex;
  flex-direction: column;
}

.form-item {
  display: flex;
  align-items: center;
  height: 96rpx;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 48rpx;
  padding: 0 36rpx;
  margin-bottom: 24rpx;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.input {
  flex: 1;
  height: 96rpx;
  line-height: 96rpx;
  font-size: 30rpx;
  color: #fff;
  margin-left: 20rpx;
}

.placeholder {
  color: rgba(255, 255, 255, 0.4);
  font-size: 28rpx;
}

.pwd-toggle {
  flex-shrink: 0;
  margin-left: 16rpx;
}

.btn-login {
  height: 96rpx;
  line-height: 96rpx;
  background: linear-gradient(135deg, #4a90e2, #357abd);
  color: #fff;
  font-size: 34rpx;
  font-weight: 700;
  border-radius: 48rpx;
  border: none;
  margin-top: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(74, 144, 226, 0.3);

  &::after {
    border: none;
  }

  &.disabled {
    background: rgba(255, 255, 255, 0.2);
    color: rgba(255, 255, 255, 0.5);
    box-shadow: none;
  }
}

.login-tips {
  margin-top: 40rpx;
  text-align: center;
}

.tip-text {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.4);
  line-height: 36rpx;
}
</style>