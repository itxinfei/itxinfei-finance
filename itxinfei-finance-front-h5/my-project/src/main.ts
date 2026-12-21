/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：uni-app Vue3 应用入口，createSSRApp 工厂函数。
 */
import { createSSRApp } from 'vue'
import App from './App.vue'

export function createApp() {
  const app = createSSRApp(App)
  return { app }
}
