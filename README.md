<p align="center"><img src="docs/brand/banner.png" alt="心飞金融 · ITXINFEI FINANCE" width="100%"/></p>

<h1 align="center">心飞金融 · 互联网金融分布式技术教学演示系统</h1>

<p align="center">
  <b>理财 · 借贷 · 风控 · 存管四域一体 · 分布式事务 / 分库分表 / 服务编排</b><br/>
  16 个根 Maven 模块、15 个启动类、577 个 Java 文件；Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + JDK 25
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-finance/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-finance/demo/admin/"><b>🖥 后台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-finance/demo/h5/"><b>📱 客户端 H5</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-finance/demo/advisor/"><b>👔 顾问端演示</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-finance.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-finance.pages.dev/demo/admin/"><b>🖥 后台演示</b></a> ·
  <a href="https://itxinfei-finance.pages.dev/demo/h5/"><b>📱 客户端 H5</b></a> ·
  <a href="https://itxinfei-finance.pages.dev/demo/advisor/"><b>👔 顾问端演示</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-finance" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-finance" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-finance/releases">版本发布</a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-finance/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-finance/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/itxinfei-finance/members"><img src="https://gitee.com/itxinfei/itxinfei-finance/badge/fork.svg?theme=gvp" alt="fork"></a>
</p>

<p align="center">
  <img src="docs/badges/jdk.svg" alt="Java 25"/>
  <img src="docs/badges/spring-boot.svg" alt="Spring Boot 4.0.10"/>
  <img src="docs/badges/spring-cloud.svg" alt="Spring Cloud 2025.1.5"/>
  <img src="docs/badges/spring-cloud-alibaba.svg" alt="Spring Cloud Alibaba 2025.1.0.0"/>
  <img src="docs/badges/license.svg" alt="License Apache-2.0"/>
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填。完整微服务需按「启动」自行准备中间件与配置。GitHub Pages 为备用镜像。</sub></p>

> ⚠️ **合规声明**：本项目是**学习用技术演示系统**，不接入真实资金、不提供任何金融产品、不构成投资或放贷建议。P2P 网贷业务在国内已于 2020 年整体清退，仓库中「出借」「投标」「标的」等概念仅用于还原分布式技术场景，不具备现实业务意义；任何基于本代码的二次开发都不得用于未经许可的金融经营活动。

---

> **⚠️ 先说清楚：克隆下来跑不起来是正常的**
>
> 本仓库只开放源码，不含建库脚本。数据库表结构与初始化数据随商业授权 / 私有化部署交付，克隆后启动连不上数据源属于预期现象，不是文件漏传。
>
> - **只想知道长什么样** → 点上面的演示地址，静态 mock 数据，不用装任何东西。
> - **要能真跑起来** → 拿预置虚拟机镜像（数据库、缓存、注册中心、消息队列全部配好，导入即用），或走私有化交付同时获取建库脚本。
> - **只想读代码、看架构** → 完全不受影响。
>
> 联系方式见文末。

## 60 秒看懂

心飞金融用理财、借贷、风控、存管四个业务域包装一套 **Spring Cloud 微服务教学工程**，重点练习分布式事务、分库分表与服务编排：注册发现（Eureka / Nacos 依赖并存）、Spring Cloud Gateway 网关、Spring Authorization Server + JWT 认证、RocketMQ 事务消息、Seata AT 分布式事务、ShardingSphere 分库分表、Apollo 配置中心、Sentinel 流控、ShedLock 调度锁与 Elasticsearch 检索。后端根 pom 聚合 16 个模块、仓库内共 15 个启动类；管理后台为 Vue 3 + Element Plus（Node 24），客户端 H5 为 Vue 2 遗留工程（Node 14 豁免线），另有 admin / h5 / advisor 三个静态演示端。

| 你关心的事 | 心飞金融怎么解 |
| --- | --- |
| 资金链路多服务一致性 | Seata 2.6 AT 模式 + RocketMQ 事务消息双保险（教学实现，非生产资金方案） |
| 交易数据量大、单库扛不住 | ShardingSphere 5.5.3 JDBC 按用户 ID 水平拆分交易库（默认开关关闭，需显式启用） |
| 限流 / 熔断规则热更新 | Sentinel 1.8.9 + Apollo 规则源（默认关闭，`itxinfei.finance.sentinel.enabled=true` 启用） |
| 定时任务多实例重复执行 | ShedLock 7.10 基于 JDBC 的分布式调度锁 |
| 完整金融微服务参考 | 账户 / 交易 / 还款 / 存管代理 / 风控 / 对账 / 检索 / 消息等服务齐全，网关统一收口 |
| 想先看界面又不想起微服务 | `docs/demo/` 三端静态 mock（admin / h5 / advisor），访问码 `itxinfei` |

> 这是**分布式金融技术学习与二次开发工程**，不是持牌金融机构系统，也不是可直接上线的资金平台；在线演示为静态 mock，见文末[边界](#边界)。

---

## 三条主线

```text
资金交易主线  account(账户) · transaction(交易/标的) · repayment(还款) · depository-agent(存管代理)
              · depository(外置银行存管模拟) · reconciliation(对账)
一致性数据主线 Seata AT(分布式事务) · RocketMQ(事务/延时/死信) · ShardingSphere(分库分表)
              · ShedLock(调度锁) · Apollo(配置) · Sentinel(流控) · Redis(缓存)
用户与治理主线 uaa(OAuth2/JWT) · consumer(用户/实名) · risk(风控) · content-search(ES 检索)
              · message/sms(通知) · file(文件) · statistics(统计) · gateway(网关) · discover(注册)
前端展示主线  manager(Vue3+EP,dev 8079) · front-h5(Vue2 遗留,Node14) · docs/demo 静态端(admin/h5/advisor)
```

以上为模块职责与技术主线梳理；Seata 全局事务、ShardingSphere 分片、RocketMQ 事务消息与存管代理交互的运行时行为需在完整中间件环境验证，见[边界](#边界)。

---

## 关键数字

| 指标 | 结果 | 口径 |
| --- | --- | --- |
| 根 Maven 模块 | **15 个** | account / common / api / gateway-server / consumer / uaa / transaction / repayment / depository-agent / risk / reconciliation / file / message / content-search / statistics（根 `pom.xml` 实测，Eureka 注册中心已移除，统一 Nacos） |
| 启动类 | **14 个** | 根 reactor 内 13 个可启动服务（common / api 为公共模块）+ 根外外置 `itxinfei-finance-depository`（`DepositoryServer`） |
| Java 源文件 | **575 个** | 不含 `target/`，2026-12-24 实测 |
| Controller / Mapper | **26 个 / 53 个** | `*Controller.java`、`*Mapper.java` 实测（大量 Java 为服务 / 配置 / 实体） |
| 管理后台页面 | **20 个 `.vue`** | `itxinfei-finance-manager`（Vue3 + Element Plus） |
| 客户端 H5 页面 | **约 166 个 `.vue`** | `itxinfei-finance-front-h5/my-project`（Vue2 工程，含 `src` 全量统计） |
| 在线演示端 | **3 个 + assets** | admin / h5 / advisor（`docs/demo/`，均有 `index.html`） |
| 技术基线 | **Boot 4.0.10 / JDK 25** | Spring Cloud 2025.1.5 · MyBatis-Plus 3.5.18.1 · RocketMQ 2.3.6 · Apollo 2.5.0 |
| 构建验证 | **compile 通过** | 2026-12-19 本机根工程 `mvn -DskipTests compile` EXIT=0 |

<sub>数字来自仓库源码、`pom.xml`、`package.json` 统计，是工程结构统计，不是性能压测数据；演示站只证明界面，不证明后端。</sub>

---

## 为什么选它

| 差异点 | 做到什么 |
| --- | --- |
| **金融四域业务包装** | 理财、借贷、风控、存管四域覆盖账户、交易、还款、对账、存管代理等典型链路 |
| **分布式技术集中练习** | Seata AT、RocketMQ 事务消息、ShardingSphere 分库分表、ShedLock、Sentinel、Apollo 一次集齐 |
| **现代技术基线** | JDK 25 + Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + MyBatis-Plus 3.5.18.1 |
| **微服务拆分细** | 16 个根模块 / 15 个启动类，按业务域与技术职责拆分，适合学习 Spring Cloud 工程结构 |
| **双前端栈** | Vue 3 + Element Plus 管理后台（Node 24）与 Vue 2 + Vuex 客户端 H5（Node 14 遗留线）并存 |
| **三端可演示** | 后台、客户端 H5、顾问端静态 mock，访问码 `itxinfei`，无需先起微服务 |
| **资料较全** | `docs/wiki`、`docs/references`、`docs/sms-service`、[`docs/存管系统说明.md`](docs/存管系统说明.md) 与商业方案齐备 |
| **许可清晰** | Apache-2.0（含 [`LICENSE`](LICENSE) 与 [`NOTICE`](NOTICE)），可自由学习与商用 |

<details>
<summary>展开：服务与实测端口</summary>

本地 `application.yml` 显式声明端口的服务（2026-12-19 实测）：

| 服务模块 | 本地端口 |
| --- | --- |
| `itxinfei-finance-account`（统一账户） | 53030 |
| `itxinfei-finance-risk`（风控） | 53040 |
| `itxinfei-finance-reconciliation`（对账） | 53050 |
| `itxinfei-finance-file`（文件） | 53060 |
| `itxinfei-finance-message`（消息） | 53061 |
| `itxinfei-finance-statistics`（统计） | 53080 |

> 网关、uaa、consumer、transaction、repayment、depository-agent、content-search 等服务的端口在本地 `application.yml` 中未显式声明，可能由 Apollo 配置中心下发或通过 `-Dserver.port=` 启动参数覆盖；**部署时以配置中心与实际启动参数为准**，不要直接套用旧版 README 中可能过时的端口表。外置 `itxinfei-finance-depository`（银行存管模拟）默认独立构建、不注册业务注册中心。

</details>

---

## 界面

> ⚠️ 以下为仓库自带静态演示站 `docs/demo/` 的 **mock 截图**（2026-12 整理），数据全为前端假数据，**不对接真实后端、非 192.168.20.88 运行环境**。

<table>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-01.png" alt="管理后台 工作台" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>管理后台</b> · 工作台（mock）</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-02.png" alt="管理后台 申请审批" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>管理后台</b> · 申请审批（mock）</sub>
</td>
</tr>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-03.png" alt="管理后台 风控名单" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>管理后台</b> · 风控名单（mock）</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-04.png" alt="管理后台 还款监控" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>管理后台</b> · 还款监控（mock）</sub>
</td>
</tr>
</table>

完整可点界面见[在线演示](https://itxinfei-finance.pages.dev/demo/)：`admin`（后台）、`h5`（客户端）、`advisor`（顾问端），入口访问码 `itxinfei`，演示账号 `admin / 123456` 已预填。`h5` 与 `advisor` 有可点静态演示，本轮未提供专属截图。

---

## 架构

```text
接入层   manager(Vue3+EP,dev 8079) · front-h5(Vue2 遗留) · docs/demo 静态端(admin/h5/advisor)
网关层   gateway-server(Spring Cloud Gateway WebFlux + Sentinel)
认证层   uaa(Spring Authorization Server 7.1.3 + JWT/OAuth2 资源服务器)
业务层   account · consumer · transaction · repayment · depository-agent · risk
         reconciliation · statistics · message · file · content-search
治理层   Nacos discovery · Apollo 2.5.0 配置 · OpenFeign
一致性层 Seata 2.6(AT) · RocketMQ 2.3.6(事务/延时/死信) · ShardingSphere 5.5.3 · ShedLock 7.10
数据层   MySQL(MyBatis-Plus 3.5.18.1 + Druid) · Redis · Elasticsearch(rest-client)
外置系统 depository(银行存管模拟,独立构建,经 depository.url 被存管代理访问)
```

调用主线：前端 → 网关 → uaa 鉴权 → 各业务服务 → MySQL / Redis / RocketMQ / Elasticsearch；跨服务资金一致性由 Seata + RocketMQ 保障，配置由 Apollo 下发，注册发现统一走 Nacos。本仓为 **Spring Cloud 微服务架构**（与单体仓不同），需要注册中心、配置中心、消息队列与数据库等中间件协同。

---

## 技术栈

| 层 | 选型（版本以 `pom.xml` / `package.json` 实测为准） |
| --- | --- |
| 基础框架 | JDK 25 · Spring Boot **4.0.10** · Spring Cloud **2025.1.5** · Spring Cloud Alibaba 2025.1.0.0（徽章口径） |
| 注册 / 配置 | Nacos discovery（`spring-cloud-starter-alibaba-nacos-discovery`）· Apollo **2.5.0**（`apollo-client`） |
| 网关 / 流控 | Spring Cloud Gateway Server WebFlux · Sentinel **1.8.9**（WebFlux 适配 + Apollo 规则源，默认关闭） |
| 认证授权 | Spring Authorization Server **7.1.3**（`spring-security-oauth2-authorization-server`）· OAuth2 JOSE / 资源服务器（本地校验 JWT，默认关闭） |
| 持久层 | MyBatis-Plus **3.5.18.1** · Druid · MySQL（`mysql-connector-j`）· Redis（`spring-boot-starter-data-redis`） |
| 分布式能力 | Seata **2.6.0**（`seata-spring-boot-starter` / `seata-all`，AT 模式）· ShardingSphere **5.5.3**（`shardingsphere-jdbc` + `shardingsphere-sharding-core`，默认关闭）· ShedLock **7.10.1**（JDBC 模板） |
| 消息 / 检索 | RocketMQ **2.3.6**（`rocketmq-spring-boot-starter`）· Elasticsearch 低级 REST 客户端（`elasticsearch-rest-client`） |
| 文档 / 序列化 | springdoc-openapi **3.2.1**（`springdoc-openapi-starter-webmvc-ui`）· FastJSON2 **2.0.66** + Jackson |
| 管理后台前端 | Vue 3.5.46 · Vite 8.4.1 · TypeScript · Element Plus 2.14.9 · Pinia 4.1.0 · vue-router 5.6.0 · axios 1.21.1 · sass · vite-plugin-svg-icons；dev 端口 **8079**，`npm run build:prod` 构建；engines node>=24.16.0 / npm>=11 |
| 客户端 H5 前端 | **Vue 2.6.11** · Vuex 3.2.0 · vue-template-compiler 2.6.11（`itxinfei-finance-front-h5/my-project`）；子工程 `.nvmrc` 为 **14.21.3**（Vue2 遗留豁免线），`npm run build:h5` 构建，建议用 HBuilderX / 兼容 Node 版本 |
| 构建 / 部署 | Maven 多模块 · npm / Vite · 仅 `deploy-cf-pages.yml` 官网部署工作流；**仓库未提供 docker-compose / Dockerfile** |

<sub>版本取自根 / 子模块 `pom.xml` 与两个前端工程 `package.json`（2026-12-19 实测）；ShardingSphere、Sentinel、OAuth2 资源服务器等能力默认关闭，需按配置开关启用。</sub>

---

## 启动

**前置环境**：JDK 25、Maven 3.9+、Node 24.16.0（管理后台；H5 工程另需 Node 14.21.3 兼容环境）、MySQL 8.x、Redis、RocketMQ 5.x、Apollo 2.x、Elasticsearch（按启用模块准备），以及 Nacos 注册中心。

**第 1 步：准备数据库与配置。** 仓库 [`docs/sql/`](docs/sql/) 目前仅提供 [`uaa.sql`](docs/sql/uaa.sql)（认证库骨架，1 张表 + 少量初始数据）、[`标的信息表_测试数据.sql`](docs/sql/标的信息表_测试数据.sql) 与 [`mysql-es.conf`](docs/sql/mysql-es.conf)。⚠️ **旧版 README 提到的 `docs/p2p_sql/` 与 `docs/Apollo_sql/` 目录当前并不存在**，仓库未随附完整业务库建表脚本与 Apollo 配置导入脚本；完整库表（账户 / 交易 / 还款 / 存管 / 对账等）与 Apollo 配置需结合 [`docs/wiki/`](docs/wiki/)、[`docs/references/`](docs/references/) 设计资料、各服务实体与 `application.yml` 自行准备。不要假设存在一键导入脚本。

**第 2 步：编译。**

```bash
mvn clean install -DskipTests
```

2026-12-19 本机根工程 `mvn -DskipTests compile` **EXIT=0**（Lombok 注解处理警告无害）。

**第 3 步：按依赖顺序启动服务。** 本工程无一键启动脚本，建议顺序：注册中心 Nacos → 认证 `uaa` → 各业务服务（account / consumer / transaction / repayment / depository-agent / risk / reconciliation / statistics / message / file / content-search）→ 网关 `gateway-server`。顺序错误时网关可能持续 503；部分服务端口由 Apollo 或 `-Dserver.port=` 下发 / 覆盖。外置存管模拟 `itxinfei-finance-depository` 需先 `mvn install -pl itxinfei-finance-common`，再 `mvn install -f itxinfei-finance-depository/pom.xml` 独立构建，详见 [`docs/存管系统说明.md`](docs/存管系统说明.md)。

**第 4 步：启动管理后台。**

```bash
cd itxinfei-finance-manager
npm install
npm run dev          # Vite 开发服务，端口 8079
npm run build:prod   # 生产构建
```

**第 5 步：启动客户端 H5。** `itxinfei-finance-front-h5/my-project` 为 Vue2 + Vuex 工程（`.nvmrc` 14.21.3），可用兼容 Node 14 的环境执行 `npm install` 与 `npm run build:h5`，或用 HBuilderX 打开；它与 Node 24 的管理后台是两套独立工具链。

**第 6 步：访问与演示。** 微服务与前端启动后按网关 / Apollo 配置联调；只想看界面可直接访问[在线演示](https://itxinfei-finance.pages.dev/demo/)，入口访问码 `itxinfei`，`admin / 123456` 已预填，静态演示不校验密码。

**配置替换提醒：** 数据库 / Redis / RocketMQ / Apollo / Eureka 口令、JWT 密钥、OAuth2 客户端密钥与第三方实名 / 短信凭据均为开发默认或需自行申请，部署必须替换；不要把真实资金、银行卡、实名信息与生产密钥提交进仓库。

---

## 文档与资源

| 内容 | 位置 |
| --- | --- |
| 在线演示（admin / h5 / advisor） | [`docs/demo/`](docs/demo/) |
| 界面截图（4 张，均为后台） | [`docs/screenshots/`](docs/screenshots/) |
| 本地徽章（5 个） | [`docs/badges/`](docs/badges/) |
| 数据库 / ES 相关脚本与配置 | [`docs/sql/`](docs/sql/)（[`uaa.sql`](docs/sql/uaa.sql) · [`标的信息表_测试数据.sql`](docs/sql/标的信息表_测试数据.sql) · [`mysql-es.conf`](docs/sql/mysql-es.conf)） |
| 存管系统说明（外置模拟） | [`docs/存管系统说明.md`](docs/存管系统说明.md) |
| 设计 / 需求 / 参考资料 | [`docs/wiki/`](docs/wiki/) · [`docs/references/`](docs/references/) · [`docs/sms-service/`](docs/sms-service/) |
| 管理后台前端（Vue3） | [`itxinfei-finance-manager/`](itxinfei-finance-manager/) |
| 客户端 H5 前端（Vue2） | [`itxinfei-finance-front-h5/my-project/`](itxinfei-finance-front-h5/my-project/) |
| 商业交付方案 | [在线查看方案](docs/paid/商业交付方案-finance.md) · [Word 版](docs/paid/商业交付方案-finance.docx) |
| 开源协议 / 声明 | [`LICENSE`](LICENSE)（Apache-2.0）· [`NOTICE`](NOTICE) |
| 贡献 / 安全 / 变更 / 设计 | [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`SECURITY.md`](SECURITY.md) · [`CHANGELOG.md`](CHANGELOG.md) · [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) · [`DESIGN.md`](DESIGN.md) |
| 公众号二维码 | [`docs/images/brand/心飞为你飞.jpg`](docs/images/brand/心飞为你飞.jpg) |
| 官网部署工作流 | [`.github/workflows/deploy-cf-pages.yml`](.github/workflows/deploy-cf-pages.yml) |
| 英文 README | [`README.en.md`](README.en.md) |

> 仓库未提供 `docker-compose.yml` / `Dockerfile`，微服务与中间件需自行编排；`docs/_astro/`、`docs/.wrangler/` 为官网构建产物，`.joycode/` 为本地 AI 工具目录（其中 Apollo 参考 SQL 不属于本仓正式交付脚本），均不作为部署依据。

---

- [模块与接口.md](docs/模块与接口.md)
- [api.html](docs/api.html)
- [doc.html](docs/doc.html)
- [02-部署与运维.md](docs/wiki/02-部署与运维.md)

## 边界

诚实说清楚，免得你踩坑：

- **金融合规红线**：本项目是技术教学演示，**不是持牌金融机构系统，不接入真实资金、不提供任何金融产品、不构成投资或放贷建议**；P2P 业务模式已退场，相关概念仅用于还原分布式技术场景。任何二次开发都不得用于未经金融监管许可的资金募集、放贷、理财或支付清算经营。
- **学习 / 二次开发工程，非生产资金平台**：`docs/demo/` 三端为静态 mock，不连微服务，不能验证真实开户、交易、放款、还款、存管与对账；未做生产级压测、安全审计与金融合规评估。
- **数据库与配置脚本不完整**：仓库未随附完整业务库建表脚本与 Apollo 配置导入脚本（旧版 README 引用的 `docs/p2p_sql/`、`docs/Apollo_sql/` 当前不存在），首次本地启动需自行按 `docs/wiki`、`docs/references` 与实体 / 配置准备库表和 Apollo 配置，否则服务可能因缺配置 / 缺表启动失败。
- **微服务多、无一键启动与容器编排**：15 个启动类需按「注册 → 认证 → 业务 → 网关」顺序启动，依赖 MySQL、Redis、RocketMQ、Apollo、Eureka、Elasticsearch 等；仓库无 compose / Dockerfile，本地完整跑通成本较高。
- **部分高级能力默认关闭**：ShardingSphere 分片（`itxinfei.finance.sharding.enabled=true`）、Sentinel 流控（`itxinfei.finance.sentinel.enabled=true`）、OAuth2 资源服务器本地 JWT 校验等需显式开启；Eureka 与 Nacos discovery 依赖并存，实际注册中心以配置为准，不要假设单一注册中心。
- **外置存管模拟**：`itxinfei-finance-depository` 是银行存管系统的外置模拟，已移出根 reactor，需独立构建，不注册业务注册中心，仅由存管代理经 `depository.url` 访问；它不是真实银行存管对接。
- **双前端工具链差异**：管理后台为 Vue 3 + Vite 8（Node 24.16.0），客户端 H5 为 Vue 2.6 + Vuex 3（子工程 `.nvmrc` 14.21.3，属 Vue2 遗留豁免线）；两者依赖与构建命令不同，不要混用 Node 版本。
- **截图与演示口径**：`docs/screenshots/` 为 2026-12 静态演示整理，`docs/demo/` 为 mock 数据，均非 192.168.20.88 运行环境；本轮未对真实运行环境截图。
- **许可注意**：本仓为 Apache-2.0（含 `NOTICE`），可自由商用，但分发时需保留版权声明、许可文本与 NOTICE；商业交付指技术开发、部署与咨询服务，不包含金融牌照、资金通道或金融产品运营。

---

## 开源版与商业交付

本仓源码以 **Apache-2.0** 协议开源（见 [`LICENSE`](LICENSE) 与 [`NOTICE`](NOTICE)），可自由学习、修改与商用，需保留版权声明与许可文件。商业方案见：[在线查看方案](docs/paid/商业交付方案-finance.md)　|　[下载 Word 版](docs/paid/商业交付方案-finance.docx)。

| 项目 | 开源版（本仓库） | 商业交付 |
| --- | --- | --- |
| 金融技术教学 | 四域微服务骨架、分布式事务 / 分库分表 / 调度示例 | 分布式架构讲解、代码走查与教学培训 |
| 微服务工程 | 16 模块源码 + 静态演示 | 服务拆分、配置中心 / 注册中心 / 消息队列落地与部署 |
| 管理后台 | Vue3 + Element Plus 后台源码 | 后台功能定制、报表与权限体系改造 |
| 客户端 H5 | Vue2 遗留 H5 工程 | 现代化重构（Vue3 / 小程序 / APP）与多端联调 |
| 部署运维 | 源码与启动说明 | 中间件编排、容器化、监控备份与压测（不含金融牌照与资金通道） |

常见合作方式：分布式金融技术教学与二次开发、微服务私有化部署、管理后台 / H5 定制、中间件与容器化落地、按年技术维护。报价按服务模块数量、端数量、中间件与集成深度算，不按仓库算；咨询写明「finance 商业咨询」，说清团队规模、目标技术栈与部署环境。**商业交付仅覆盖技术开发与运维，不提供任何金融产品、资金池或持牌经营服务。**

## 授权与联系

本项目基于 [Apache License 2.0](LICENSE) 开源，详见 [`LICENSE`](LICENSE) 与 [`NOTICE`](NOTICE)；技术合作与私有化交付请邮件联系。

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞（扫码关注）

<p align="center"><img src="docs/images/brand/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="150"/></p>

- Gitee：[gitee.com/itxinfei/itxinfei-finance](https://gitee.com/itxinfei/itxinfei-finance)
- GitHub：[github.com/itxinfei/itxinfei-finance](https://github.com/itxinfei/itxinfei-finance)

---

## FAQ

**这是一个真实的 P2P / 理财平台吗？能直接运营吗？**
不是。它是还原 P2P 时代技术场景的**教学演示系统**，不接入真实资金、不提供金融产品、不构成投资建议；P2P 网贷已在国内整体清退，任何运营性使用都需要相应金融牌照与合规评估，本项目不提供这些能力。

**为什么旧 README 里的 `docs/p2p_sql/`、`docs/Apollo_sql/` 找不到了？**
当前仓库 `docs/` 下没有这两个目录，完整业务库脚本与 Apollo 配置导入脚本未随仓提供；现有的是 [`docs/sql/`](docs/sql/) 下的 `uaa.sql`、标的测试数据与 `mysql-es.conf`，以及 `docs/wiki`、`docs/references` 设计资料。首次启动需自行准备库表与 Apollo 配置，不要照搬旧版失效命令。

**服务端口为什么和旧版端口表对不上？**
旧版端口表是早期规划，当前仅 7 个服务在本地 `application.yml` 显式声明端口（见[架构](#架构)展开表），其余由 Apollo 配置或 `-Dserver.port=` 启动参数下发。部署时以配置中心与实际启动参数为准，不要硬套旧表。

**管理后台和客户端 H5 为什么技术栈、Node 版本不一样？**
`itxinfei-finance-manager` 是 Vue 3.5 + Vite 8 + Element Plus 2.14.9（Node 24.16.0，dev 8079）；`itxinfei-finance-front-h5/my-project` 是 Vue 2.6 + Vuex 3 的遗留 H5 工程（子工程 `.nvmrc` 14.21.3）。两者是独立工具链，分别安装依赖与构建。

**advisor 顾问端有独立前端工程吗？**
没有。`docs/demo/advisor` 是官网静态 mock 演示端；随仓可构建前端只有 manager（Vue3）与 front-h5（Vue2）两个工程。

**注册中心到底是 Eureka 还是 Nacos？**
两者依赖并存：`discover-server` 是 Eureka 注册中心（`spring-cloud-starter-netflix-eureka-server`），同时部分模块引入了 `spring-cloud-starter-alibaba-nacos-discovery`。实际启用哪一个以各服务配置与配置中心为准，学习时建议先按 Eureka 主链路启动。

**ShardingSphere / Sentinel / OAuth2 资源服务器为什么默认不生效？**
它们采用开关式装配：ShardingSphere 需 `itxinfei.finance.sharding.enabled=true`，Sentinel 需 `itxinfei.finance.sentinel.enabled=true`，OAuth2 资源服务器本地 JWT 校验默认关闭；启用前请先准备对应数据源、规则源与密钥配置。

**`itxinfei-finance-depository` 为什么要单独构建？**
它是外置银行存管系统的模拟实现，已移出根 reactor（根 pom 不含该 module），不注册业务注册中心，只被存管代理通过 `depository.url` 访问；需先安装 common 模块，再在其目录独立 `mvn install`，详见 [`docs/存管系统说明.md`](docs/存管系统说明.md)。

**微服务启动顺序错了会怎样？**
通常表现为网关持续 503 或服务找不到依赖；建议按「注册中心 discover → 认证 uaa → 业务服务 → 网关 gateway」顺序启动，并确保 Apollo、MySQL、Redis、RocketMQ 等中间件就绪。

**演示账号是什么？**
静态演示站三端（admin / h5 / advisor）均预填 `admin / 123456`，仅用于前端 mock 登录；接入后端后以 uaa 认证服务与数据库用户体系为准。

**Apache-2.0 和商业授权是什么关系？**
源码以 Apache-2.0 开源，可自由使用与商用（保留版权与 NOTICE）；「商业交付」指在开源基础上的定制开发、部署、培训与运维服务，并非强制购买的闭源授权，也不包含金融牌照或资金通道。

---

## 参与贡献

Issue 与 PR 都欢迎，方向先在 Issue 里聊清楚再动手。主分支统一为 `master`（不使用 `main`）；提交信息遵循 Conventional Commits（`type(scope): 中文简述`）。后端改动后在根目录执行 `mvn -DskipTests clean compile`，管理后台在 `itxinfei-finance-manager` 执行 `npm run build:prod`，H5 工程按其 Vue2 工具链构建。**涉及金融业务的 PR 不得引入真实资金划转、支付清算或未经许可的金融产品运营逻辑。** 详见 [`CONTRIBUTING.md`](CONTRIBUTING.md) 与 [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md)。

---

<p align="center"><sub>心飞金融 · JDK 25 · Spring Boot 4.0.10 · Spring Cloud 2025.1.5 · Apache-2.0 · 教学演示，不构成投资建议</sub></p>