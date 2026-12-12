// Pinia stores（setup 风格）——由 Vuex 迁移而来，原 modules/app、modules/settings、modules/user 行为保持一致
import { defineStore } from 'pinia'
import { reactive, ref } from 'vue'
import Cookies from 'js-cookie'
import defaultSettings from '@/settings'
import { login, logout, getInfo, getMyMenus } from '@/api/user'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { resetRouter } from '@/router'

// app store：侧边栏折叠状态 + 设备类型（原 app 模块，TOGGLE_SIDEBAR 等 mutations 改为直接函数）
export const useAppStore = defineStore('app', () => {
  const sidebar = reactive({
    opened: Cookies.get('sidebarStatus') ? !!+Cookies.get('sidebarStatus') : true,
    withoutAnimation: false
  })
  const device = ref('desktop')

  function toggleSideBar() {
    sidebar.opened = !sidebar.opened
    sidebar.withoutAnimation = false
    Cookies.set('sidebarStatus', sidebar.opened ? 1 : 0)
  }
  function closeSideBar(withoutAnimation) {
    Cookies.set('sidebarStatus', 0)
    sidebar.opened = false
    sidebar.withoutAnimation = withoutAnimation
  }
  function toggleDevice(d) {
    device.value = d
  }
  return { sidebar, device, toggleSideBar, closeSideBar, toggleDevice }
})

// settings store：布局设置开关（原 settings 模块，CHANGE_SETTING 按 key 分发）
export const useSettingsStore = defineStore('settings', () => {
  const { showSettings, fixedHeader, sidebarLogo } = defaultSettings
  const showSettingsRef = ref(showSettings)
  const fixedHeaderRef = ref(fixedHeader)
  const sidebarLogoRef = ref(sidebarLogo)
  function changeSetting({ key, value }) {
    if (key === 'showSettings') showSettingsRef.value = value
    else if (key === 'fixedHeader') fixedHeaderRef.value = value
    else if (key === 'sidebarLogo') sidebarLogoRef.value = value
  }
  return { showSettings: showSettingsRef, fixedHeader: fixedHeaderRef, sidebarLogo: sidebarLogoRef, changeSetting }
})

// user store：登录态 / 用户信息 / RBAC 授权菜单（原 user 模块）
export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const name = ref('')
  const avatar = ref('')
  // RBAC：已授权菜单（后端按权限过滤后返回）
  const menus = ref([])

  // user login
  function login(userInfo) {
    const { username } = userInfo
    return new Promise((resolve, reject) => {
      login({ ...userInfo, username: username.trim() }).then(response => {
        token.value = response.access_token
        setToken(response.access_token)
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  }

  // get user info
  function getInfo() {
    return new Promise((resolve, reject) => {
      getInfo(token.value).then(response => {
        const { result } = response
        if (!result) {
          reject('Verification failed, please Login again.')
          return
        }
        const { username, avatar } = result
        name.value = username
        avatar.value = 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif'
        resolve(result)
      }).catch(error => {
        reject(error)
      })
    })
  }

  // 拉取授权菜单（RBAC）；失败时置空，侧边栏按“无授权即隐藏”处理
  function fetchMenus() {
    return new Promise((resolve, reject) => {
      getMyMenus().then(response => {
        const result = response.result || []
        menus.value = result
        resolve(result)
      }).catch(error => {
        menus.value = []
        reject(error)
      })
    })
  }

  // user logout
  function logout() {
    return new Promise((resolve, reject) => {
      logout(token.value).then(() => {
        token.value = ''
        menus.value = []
        removeToken()
        resetRouter()
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  }

  // remove token
  function resetToken() {
    return new Promise(resolve => {
      token.value = ''
      removeToken()
      resolve()
    })
  }

  return { token, name, avatar, menus, login, getInfo, fetchMenus, logout, resetToken }
})
