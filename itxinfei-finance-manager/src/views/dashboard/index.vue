<template>
  <div class="dashboard-container">
    <div class="dashboard-text">这里是首页！</div>
  </div>
</template>

<script>
import { useUserStore } from '@/store'

export default {
  name: 'Dashboard',
  created() {
    // Options API 下在 created 取 store 实例（pinia 已由 main.js 安装）
    this.userStore = useUserStore()
  },
  computed: {
    name() {
      return this.userStore.name
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard {
  &-container {
    margin: 30px;
  }
  &-text {
    font-size: 30px;
    line-height: 46px;
  }
}
</style>
