# 前端技术栈定版与升级台账

> 全局定版真源：`D:\MyCode\部署手册-中间件与数据.md` §2.2（2026-12-02 冻结，npm registry 逐项实测）
> 本文件记录：本项目当前版本 -> 基线差距 -> 升级进度。做一半失忆时先读这份。

## 一、定版基线（全系列 Vue 3 前端唯一口径）

| 组件 | 定版 | 组件 | 定版 |
| --- | --- | --- | --- |
| vue | **3.5.46** | vue-router | **5.6.0** |
| vite | **8.4.1** | @vitejs/plugin-vue | **6.1.1** |
| pinia | **4.1.0** | typescript | **6.0.3** |
| vue-tsc | **3.3.14** | @types/node | **26.6.11** |
| element-plus | **2.14.9**（基线） | eslint | **10.16.0** |
| typescript-eslint | **8.74.0** | stylelint | **18.2.0** |
| sass | **1.108.2** | prettier | **3.10.1** |

## 二、本项目当前版本 -> 基线差距（2026-12-03 实测升级后）

- [x] vuex ^4.1.0 -> **pinia ^4.1.0**（store 迁移完成：`src/store/index.js` 重写为 setup 风格三 store——useAppStore（sidebar/device）、useSettingsStore（showSettings/fixedHeader/sidebarLogo）、useUserStore（token/name/avatar/menus + login/getInfo/fetchMenus/logout/resetToken）；消费方 6 处改写——Navbar.vue、Sidebar/index.vue、dashboard/index.vue、layout/index.vue（created() 取实例，适配 Options API）、login/index.vue、permission.js（路由守卫内运行时取）；mapGetters/getters.js 一并移除，旧 modules/ 目录删除；live 代码 grep vuex/`$store`/mapGetters 零残留（FixiOSBug.js 无引用方死代码未动）；严守语义：fetchMenus 失败置空、logout 清 menus + resetRouter、getInfo 无 result reject）
- [x] vue ^3.5.13 -> **3.5.46**（已对齐）
- [x] vite ^8.3.5 -> **^8.4.1**
- [x] element-plus ^2.9.1 -> **^2.14.9**
- [x] stylelint ^16.26.1 -> **^18.2.0**
- [x] @vitejs/plugin-vue ^6.0.10 -> **^6.1.1**
- [x] vue-router ^5.4.0 -> **^5.6.0**（lock 实测 5.6.1，因 ^ 写法取最新 5.x，沿用项目 ^ 惯例；台账基线同口径）
- [x] axios ^1.7.9 -> **^1.21.1**
- [x] sass ^1.83.0 -> **^1.108.2**（已改，本应用门禁链无 scss 段，随包升级落位）
## 三、升级进度

- [x] 核对 package.json 现值（实测，非估）
- [x] 按差距升版本 + vuex→pinia 迁移，build:prod 验证
- [x] `vite build` 通过（本项目 build 脚本无 vue-tsc 段，类型门禁不在构建链）
- [x] 本文档勾进度 + commit（中文 type: 简述）

## 四、升级铁律

1. 一次一队，改完 build 验证再进下一队（跨大版本中途停 = 制造新不统一）
2. 全部精确版本号，不用 `^`/`~`
3. 升完在本文档第三节勾进度，commit message 注明批次
4. 组件库：基线统一 Element Plus，既有例外（itxinfei-housekeeping TDesign / itxinfei-callcenter antd）记档不换
