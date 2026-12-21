/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：网络请求封装。统一走 uni.request，处理 token、登录失效、错误回调。
 */

// 后端地址和文件服务地址
const BaseUrl = 'http://127.0.0.1:53010/'
const FileServiceUrl = 'http://127.0.0.1:56082/farming'

interface RequestOptions {
  url?: string
  params?: Record<string, unknown>
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
}

interface RequestResult {
  data: {
    code: number
    msg?: string
    result?: unknown
    access_token?: string
    [key: string]: unknown
  }
  statusCode?: number
}

function request({ url = '', params = {}, method = 'GET' }: RequestOptions): Promise<RequestResult> {
  let token = ''

  uni.getStorage({
    key: 'access_token',
    success: (res) => {
      token = res.data as string
    },
  })

  let state = token === '' ? true : false

  if (
    url === 'uaa/oauth2/token' ||
    url === 'account/sms' ||
    url.search('account/sms/') === 0 ||
    url === 'account/mobiles' ||
    url.search('account/mobiles/') === 0
  ) {
    state = false
  }

  if (state) {
    uni.showToast({
      icon: 'none',
      title: '登录失效，请重新登录！',
    })
    uni.navigateTo({ url: '/pages/user/login' })
  }

  let header: Record<string, string> = {
    Accept: 'application/json',
    'Access-Control-Allow-Origin': '*',
    'Content-Type': 'application/json',
  }
  if (url === 'uaa/oauth2/token') {
    header = { ...header, 'Content-Type': 'application/x-www-form-urlencoded' }
  }

  if (token) {
    header = { ...header, Authorization: `Bearer ${token}` }
  }

  return new Promise<RequestResult>((resolve, reject) => {
    uni.request({
      url: BaseUrl + url,
      data: params,
      header,
      method,
      success: (res) => {
        const body = res.data as RequestResult['data']
        if (body.code === 0) {
          resolve(res as RequestResult)
        } else {
          if (String(body.msg || '').indexOf('Access token expired') > -1) {
            uni.clearStorage()
            uni.navigateTo({ url: '/pages/user/login' })
          } else {
            reject(res as RequestResult)
          }
        }
      },
      fail: (err) => {
        const error: RequestResult = { data: { msg: err } }
        reject(error)
      },
    })
  })
}

export function requestFn(url: string, param?: Record<string, unknown>, method?: 'GET' | 'POST' | 'PUT' | 'DELETE'): Promise<RequestResult> {
  return request({ url, params: param, method: method || 'GET' })
}

export { BaseUrl as baseUrl, FileServiceUrl as fileServiceUrl }

export default {
  request: requestFn,
  baseUrl: BaseUrl,
  fileServiceUrl: FileServiceUrl,
}
