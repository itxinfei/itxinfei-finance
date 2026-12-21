/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：通用工具函数：金额格式化、小数处理、脱敏、日期格式化。
 */

/** 金额隔三位加逗号 */
export function priceFormat(num: number | string): string | number {
  return num && parseFloat(String(num)).toLocaleString()
}

/** 获取服务源地址 */
export function getBaseUrl(): string {
  return typeof window !== 'undefined' ? window.location.origin : ''
}

/** 小数点处理 */
export function numberPoint(num: number | string, n: number): string {
  return num && Number(num).toFixed(n)
}

/** 手机号、身份证部分换星处理 */
export function numReplaceStar(num: number | string, st: number, end: number): string {
  const str = String(num)
  const lastDat = str.substr(0, st) + '*****' + str.substr(end, str.length)
  return lastDat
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
