import { login, logout, getInfo, getMyMenus } from '@/api/user'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { resetRouter } from '@/router'

const state = {
  token: getToken(),
  name: '',
  avatar: '',
  // RBAC：已授权菜单（后端按权限过滤后返回）
  menus: []
}

const mutations = {
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  },
  SET_MENUS: (state, menus) => {
    state.menus = menus || []
  }
}

const actions = {
  // user login
  login({ commit }, userInfo) {
    const { username } = userInfo
    // console.log(888, {...userInfo})
    // username: username.trim(), password: password
    return new Promise((resolve, reject) => {
      login({ ...userInfo, username: username.trim() }).then(response => {
        commit('SET_TOKEN', response.access_token)
        setToken(response.access_token)
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // get user info
  getInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      getInfo(state.token).then(response => {
        const { result } = response

        if (!result) {
          reject('Verification failed, please Login again.')
        }

        const { username, avatar } = result

        commit('SET_NAME', username)
        commit('SET_AVATAR', 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif')
        resolve(result)
      }).catch(error => {
        reject(error)
      })
    })
  },

  // 拉取授权菜单（RBAC）；失败时置空，侧边栏按“无授权即隐藏”处理
  fetchMenus({ commit }) {
    return new Promise((resolve, reject) => {
      getMyMenus().then(response => {
        const result = response.result || []
        commit('SET_MENUS', result)
        resolve(result)
      }).catch(error => {
        commit('SET_MENUS', [])
        reject(error)
      })
    })
  },

  // user logout
  logout({ commit, state }) {
    return new Promise((resolve, reject) => {
      logout(state.token).then(() => {
        commit('SET_TOKEN', '')
        commit('SET_MENUS', [])
        removeToken()
        resetRouter()
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // remove token
  resetToken({ commit }) {
    return new Promise(resolve => {
      commit('SET_TOKEN', '')
      removeToken()
      resolve()
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}

