<template>
  <div :class="{'has-logo':showLogo}">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :background-color="variables.menuBg"
        :text-color="variables.menuText"
        :unique-opened="false"
        :active-text-color="variables.menuActiveText"
        :collapse-transition="false"
        mode="vertical"
      >
        <sidebar-item v-for="route in routes" :key="route.path" :item="route" :base-path="route.path" />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script>
import { useAppStore, useUserStore, useSettingsStore } from '@/store'
import Logo from './Logo'
import SidebarItem from './SidebarItem'
import variables from '@/styles/variables.module.scss'

export default {
  components: { SidebarItem, Logo },
  created() {
    // Options API 下在 created 取 store 实例（pinia 已由 main.js 安装）
    this.appStore = useAppStore()
    this.userStore = useUserStore()
    this.settingsStore = useSettingsStore()
  },
  computed: {
    sidebar() {
      return this.appStore.sidebar
    },
    // RBAC：已授权菜单 URL 集合（原 getters.menuUrls）
    menuUrls() {
      return this.userStore.menus.map(menu => menu.url)
    },
    // RBAC：带 menuUrl 的菜单项按授权集合显隐；无 menuUrl 的保持现状可见
    routes() {
      const allowed = this.menuUrls || []
      const result = []
      this.$router.options.routes.forEach(route => {
        if (!route.children || route.children.length === 0) {
          result.push(route)
          return
        }
        const children = route.children.filter(child => {
          const needUrl = child.meta && child.meta.menuUrl
          return !needUrl || allowed.indexOf(needUrl) !== -1
        })
        if (children.length > 0) {
          result.push({ ...route, children })
        }
      })
      return result
    },
    activeMenu() {
      const route = this.$route
      const { meta, path } = route
      // if set path, the sidebar will highlight the path you set
      if (meta.activeMenu) {
        return meta.activeMenu
      }
      return path
    },
    showLogo() {
      return this.settingsStore.sidebarLogo
    },
    variables() {
      return variables
    },
    isCollapse() {
      return !this.sidebar.opened
    }
  }
}
</script>
