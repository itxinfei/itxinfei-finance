/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：全局状态（替代原 vuex）。承载存管数据与出借信息。
 */
import { reactive } from 'vue'

export interface FinanceState {
  openStorageData: Record<string, unknown>
  lendInfo: Record<string, unknown>
}

export const state = reactive<FinanceState>({
  openStorageData: {},
  lendInfo: {},
})

export function setOpenStorageData(storageData: Record<string, unknown>) {
  state.openStorageData = storageData
}

export function setLendInfo(userInfo: Record<string, unknown>) {
  state.lendInfo = userInfo
}
