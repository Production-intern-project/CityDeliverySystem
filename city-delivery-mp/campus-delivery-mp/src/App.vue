<script>
export default {
  onLaunch() {
    console.log('城市配送 App Launch')
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.reLaunch({ url: '/pages/login/login' })
    }
  },
  onShow() {
    console.log('城市配送 App Show')
  },
  onHide() {
    console.log('城市配送 App Hide')
  }
}
</script>

<style lang="scss">
/* 引入全局主题样式 */
@import '@/styles/theme.scss';
</style>
