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

// 管理端分页查询用户列表（xfjr-consumer）
export function getConsumerList(params) {
  return request({
    url: '/consumer/m/consumers',
    method: 'get',
    params
  })
}
