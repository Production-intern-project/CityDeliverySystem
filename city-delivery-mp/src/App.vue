<script>
export default {
  onLaunch() {
    console.log('城市智能配送 App Launch')
    // 检查登录态
    const token = uni.getStorageSync('token')
    if (!token) {
      // 未登录则跳转登录页
      uni.reLaunch({ url: '/pages/login/login' })
    }
  },
  onShow() {
    console.log('城市智能配送 App Show')
  },
  onHide() {
    console.log('城市智能配送 App Hide')
  }
}
</script>

<style lang="scss">
/* 全局样式 */
page {
  background: #f5f5f5;
}

view {
  box-sizing: border-box;
}

/* 引入全局主题样式 */
@import '@/styles/theme.scss';
</style>
