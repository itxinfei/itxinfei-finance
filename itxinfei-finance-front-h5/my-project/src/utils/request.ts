/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：网络请求封装。统一走 uni.request，处理 token、登录失效、错误回调。
 */

/**
 * 后端地址与文件服务地址（FE-03：可配置化，禁止写死）。
 * 默认值对应本机联调：网关 53010、文件服务 53060（POST /l/files）。
 * 生产通过 VITE_API_BASE_URL / VITE_FILE_SERVICE_URL 注入（同源部署时应配成相对路径或网关域名）。
 */
const BaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:53010/'
const FileServiceUrl = import.meta.env.VITE_FILE_SERVICE_URL || 'http://127.0.0.1:53060/l/files'

/** 免登录白名单：令牌端点、短信、登录注册用的手机号校验 */
const TOKEN_FREE_URLS = [
  'uaa/oauth2/token',
  'account/sms',
  'account/mobiles',
]

/** 失效令牌特征：401 一律按登录失效处理（FE-H5-02） */
function isTokenExpired(statusCode?: number, msg?: string): boolean {
  if (statusCode === 401) {
    return true
  }
  const text = String(msg || '')
  return text.indexOf('Access token expired') > -1 || text.indexOf('令牌已过期') > -1
}

/** 清理本地凭证（定向清除，避免 clearStorage 连带清掉页面缓存数据） */
function clearAuthStorage() {
  uni.removeStorageSync('access_token')
  uni.removeStorageSync('loginData')
  uni.removeStorageSync('userInfo')
}

interface RequestOptions {
  url?: string
  params?: Record<string, unknown>
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  /** FE-04：提交类请求置 true，统一弹全屏 loading，结束后自动隐藏 */
  loading?: boolean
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

function request({ url = '', params = {}, method = 'GET', loading = false }: RequestOptions): Promise<RequestResult> {
  // getStorageSync：必须同步读取——异步回调里赋值时下方判断已执行完，token 恒为空会导致
  // 每个需登录请求都误判「登录失效」并跳登录页（本轮修复的核心缺陷）。
  const token = (uni.getStorageSync('access_token') || '') as string

  const tokenFree =
    TOKEN_FREE_URLS.includes(url) || TOKEN_FREE_URLS.some((prefix) => url.startsWith(`${prefix}/`))

  if (!tokenFree && !token) {
    uni.showToast({
      icon: 'none',
      title: '登录失效，请重新登录！',
    })
    uni.navigateTo({ url: '/pages/user/login' })
    return Promise.reject({ data: { msg: '登录失效，请重新登录' } } as RequestResult)
  }

  const contentType =
    url === 'uaa/oauth2/token' ? 'application/x-www-form-urlencoded' : 'application/json'

  const header: Record<string, string> = {
    Accept: 'application/json',
    'Content-Type': contentType,
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  }

  if (loading) {
    uni.showLoading({ title: '处理中', mask: true })
  }

  const promise = new Promise<RequestResult>((resolve, reject) => {
    uni.request({
      url: BaseUrl + url,
      data: params,
      header,
      method,
      success: (res) => {
        const body = res.data as RequestResult['data']
        if (body && body.code === 0) {
          resolve(res as RequestResult)
          return
        }
        // 401 / 令牌过期：清凭证 + 跳登录（FE-H5-02）
        if (isTokenExpired(res.statusCode, body?.msg)) {
          clearAuthStorage()
          uni.navigateTo({ url: '/pages/user/login' })
        }
        reject(res as RequestResult)
      },
      fail: (err) => {
        const error: RequestResult = { data: { msg: err } }
        reject(error)
      },
    })
  })

  return promise.finally(() => {
    if (loading) {
      uni.hideLoading()
    }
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
