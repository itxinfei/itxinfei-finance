/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：通用工具函数：金额格式化、小数处理、脱敏、日期格式化。
 */

/**
 * 金额展示统一格式：千分位 + 2 位小数（FE-H5-04）。
 * 空值返回空串；非数字原样返回，避免把异常数据吞成 0。
 */
export function priceFormat(num: number | string): string {
  if (num === null || num === undefined || num === '') return ''
  const n = Number(num)
  if (Number.isNaN(n)) return String(num)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/**
 * 年化利率百分比展示（FE-H5-04）：后端存小数（如 0.085），统一乘 100 后保留 2 位小数。
 * 全站口径与 manager / 其他页面保持一致，禁止裸渲染 annualRate。
 */
export function ratePercent(rate: number | string): string {
  if (rate === null || rate === undefined || rate === '') return ''
  const n = Number(rate)
  if (!Number.isFinite(n)) return ''
  return (n * 100).toFixed(2)
}

/** 获取服务源地址 */
export function getBaseUrl(): string {
  return typeof window !== 'undefined' ? window.location.origin : ''
}

/** 小数点处理 */
export function numberPoint(num: number | string, n: number): string {
  return num && Number(num).toFixed(n)
}

/** 手机号、身份证部分换星处理（FE-H5-05）：保留前 st 位与 end 之后的部分，中间打码 */
export function numReplaceStar(num: number | string, st: number, end: number): string {
  const str = String(num ?? '')
  if (!str) return ''
  const s = Math.max(0, st)
  const e = Math.min(str.length, Math.max(s, end))
  return str.slice(0, s) + '*****' + str.slice(e)
}

/** 日期转化 */
export function dateFormat({ date = '', rule = 'y-m-d h:m:s' }: { date?: string; rule?: string }): string {
  const time = new Date(date)
  let fullTime = rule.replace(/y/, String(time.getFullYear()))
  fullTime = fullTime.replace(/m/, String(time.getMonth() + 1))
  fullTime = fullTime.replace(/d/, String(time.getDate()))
  fullTime = fullTime.replace(/h/, String(time.getHours()))
  fullTime = fullTime.replace(/m/, String(time.getMinutes()))
  fullTime = fullTime.replace(/s/, String(time.getSeconds()))
  return fullTime
}
