import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/uaa/oauth2/token',
    method: 'post',
    data
  })
}

export function getInfo(token) {
  return request({
    url: '/consumer/my/consumers',
    method: 'get',
    params: { token }
  })
}

export function logout() {
  return request({
    url: '/consumer/my/consumers',
    method: 'post'
  })
}

// 管理端分页查询用户列表（itxinfei-finance-consumer）
export function getConsumerList(params) {
  return request({
    url: '/consumer/m/consumers',
    method: 'get',
    params
  })
}

// 当前登录用户的授权菜单（RBAC，后端已按权限过滤）
export function getMyMenus() {
  return request({
    url: '/consumer/api/v1/my/menus',
    method: 'get'
  })
}
