# 变更记录

按时间倒序记录对行为、配置或依赖有实际影响的变更；纯文案与措辞调整不列入。

## v3.1.0（2026-12-25）

### 新增

- feat(analytics): 官网 canonical/og 统一为 CF Pages 根域并接入 Web Analytics
- feat(analytics): 官网接入 Cloudflare Web Analytics 双轨埋点
- feat(demo): 演示站统一扫码门禁与登录图形验证码
- feat: 演示站补真实登录页，访问码弹窗浮在登录页之上
- feat: 官网迁移 v9 Astro 母版
- feat: 演示站首屏改为登录页，未通关前不展示后台（访问码 itxinfei）
- feat: 演示站首屏统一为公众号口令登录门禁（口令 itxinfei）
- feat(demo): 演示端统一先登录（admin/123456）
- feat: 演示页扫码识别后定位对应单据并高亮
- feat: 演示页统一支持扫码取景（有扫码入口即开摄像头）
- feat: 补齐全套品牌物料（logo/favicon/og/小程序/UI兜底）

### 修复

- fix: 前端 client_secret 改环境变量注入，去明文与旧客户端名
- fix(analytics): 修复 GitHub Pages 云统计信标未加载
- fix(finance): SCA BOM groupId 改为 com.alibaba.cloud
- fix: finance-manager 钉板去 ^ 对齐基线
- fix: pom版本号对齐部署手册冻结基线
- fix(docs): 官网页图片资源改名对齐 itxinfei-* 引用，修复首屏与 og 图 404
- fix(naming): 补齐 META-INF 自动配置注册文件与残留引用中的旧包名
- fix: 包声明与目录归位，清理残留旧代号
- fix(site): 站点基路径由 /xfjr/ 改为 /itxinfei-finance/，修复 GitHub Pages 改名后样式丢载
- fix: 账变流水并发幂等补写余额快照，存管通知解包内层 payload，排除 rocketmq 传递 okhttp5 冲突
- fix(xfjr-uaa): 兼容 SAS 7.x JWT 令牌生成并修正密码授权主体与错误页放行
- fix: 门禁脚本与二维码改短缓存，避免改版后老访客拿旧版
- fix: 门禁 SDK 缺省按演示登录页骨架渲染，杜绝后台先渲染再盖遮罩
- fix: 内部资料补 302 兜底并规范重定向前缀顺序
- fix: 首页首屏图 srcset 同步站点前缀，消除 GitHub Pages 裂图
- fix: 访问码弹窗一律水平居中，取消演示登录页下的左偏布局
- fix: 首页首屏图补站点前缀，GitHub Pages 镜像不再裂图
- fix: 演示站门禁改为浮在演示页上的轻模糊弹层
- fix(docs): 补 CF 路径前缀映射，修复演示入口落首页
- fix(build): 根 POM 改为继承官方 spring-boot-starter-parent 4.0.10，移除对本地私有父 POM 的依赖
- …… 另 6 条

### 性能

- perf: 门禁二维码改为内联 data URI，去掉独立图片请求并加一次失败重试
- perf(docs): 补 Cloudflare 响应头长缓存规则

### 文档与维护

- docs: 官网与演示链接切换到 Cloudflare Pages
- chore: 补齐开源协作基建（CODEOWNERS / dependabot / 行为准则）
- docs(readme): 开头点明克隆后跑不起来是正常的，避免重复提问
- chore: 删除 itxinfei-finance-discover-server（Eureka Server）目录
- refactor: 移除 Eureka 注册中心依赖，注册发现统一到 Nacos（订正 README/端口表/启动顺序）
- build: 加 .mvn/jvm.config 抑制 lombok 在 JDK25 的 Unsafe 弃用告警
- style: 字体栈统一 Noto Sans SC 优先，清理商业字体声明
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- chore: 同步 lockfile（依赖去 ^/~ 钉版后）
- chore: 前端依赖去 ^/~，钉精确版本
- refactor: 清理旧代号，agent 系统属性与栈说明统一现名
- chore: 清理冗余 yarn.lock，统一保留 package-lock.json
- refactor(ui): H5 工程由 vue-cli 迁移到 vite，移除 babel/postcss 与环境配置
- chore(security): SCA 依赖版本对齐（httpcore5 5.4.3 / httpclient5 5.6.3 / commons-compress 1.28.0 / poi 6.0.0 / minio 8.6.0 / guava 33.7.2-jre / commons-io 2.22.0 / commons-beanutils 1.11.0 / commons-collections 3.2.2 / httpclient 4.5.14）+ 明文凭据改环境变量注入
- docs: README 补接口与部署文档入口
- docs: 按九段模板统一 README 结构并核对技术栈与合规边界
- refactor: 统一作者署名为 itxinfei
- docs: 价目表补充声明——模板参考价，非最终报价（2026-12-18）
- docs: 商业交付方案价格整体上浮 30%，年维护最低 1.5 万（2026-12-18）
- docs: 补齐商业交付文档入库并放行 docs/paid
- …… 另 66 条

### 其它

- 演示站补齐到 3 端并统一官网页脚，官网演示矩阵同步


## 2026-11-29 FR-107/108 异步通知闭环（MQ 消费 + 补偿扫描）

### 接口与规则
- 启用存管侧原被注释的结果通知：`RechargeDetailsServiceImpl`/`WithdrawDetailsServiceImpl` 在成功与失败路径各调一次 `GatewayMessageProducer`，共 4 处，发往 `TP_GATEWAY_NOTIFY`（tag `RECHARGE`/`WITHDRAW`）。
- `itxinfei-finance-account` 引入 `rocketmq-spring-boot-starter`（版本由根 BOM 管理），新增两个消费者 `RechargeNotifyConsumer`/`WithdrawNotifyConsumer`（`@RocketMQMessageListener` 按 tag 过滤，各自独立 consumerGroup），统一走 `FundNotifyService.handle(bizType, json)`。
- 幂等口径（AC2）：以 `REQUEST_NO` 为键；记录已非待处理直接忽略；仅「待处理」时落终态。成功后按记录回填的 `ACCOUNT_ID` 写 `account_flow`，`saveFlow` 自身按 `BIZ_NO` 唯一约束二次去重。报文兼容顶层 `status` 与 `transactionStatus=SUCCESS/FAIL` 两种表达，`status=0` 视为仍待处理、不落终态。
- 补偿扫描（AC3）：新增存管内部查询端点 `GET /l/fund-records/recharge/{requestNo}`、`GET /l/fund-records/withdraw/{requestNo}`（返回 requestNo/userNo/amount/status）；`FundCompensateScheduler` 每 5 分钟扫 `CALLBACK_STATUS=0` 且创建时间早于 5 分钟的记录（单轮上限 100 条），回查存管后复用同一 `applyResult` 幂等更新，单条异常不中断整轮。
- 数据变更：`recharge_record`/`withdraw_record` 补 `ACCOUNT_ID` 列（迁移脚本幂等），供通知到达时定位账户；`FundServiceImpl` 落库时回填。
- 配置：`application.yml` 增 `rocketmq.name-server`（默认 `192.168.20.88:9876`，Apollo 需配）、`fund.compensate.{interval-ms,max-count,timeout-minutes}`；`AccountService` 加 `@EnableScheduling`。

### 验证与未完成
- 新增 `FundNotifyServiceTest` 7 例（成功入账、失败不写流水、重复通知幂等、未知流水号、待处理状态、`transactionStatus` 兼容、坏报文容错）与 `FundCompensateSchedulerTest` 3 例（转发成功、待处理跳过、单条异常不中断）；`itxinfei-finance-account` 非上下文单测 37 例通过、`itxinfei-finance-consumer` 全量 59 例通过；存管独立构建 BUILD SUCCESS；全仓 `mvn clean install -DskipTests` BUILD SUCCESS。
- 未完成（如实标注）：存管唯一测试 `BankCardServiceTest` 为 `@SpringBootTest`，因 `sqlSessionFactory`/数据源未就绪加载失败（既有环境问题，本批未触碰其数据源与 Mapper）；未做运行时联调——需先起 RocketMQ、Apollo 配 `rocketmq.name-server`、并确认存管通知 topic/consumerGroup 可通，否则补偿任务会持续空转（无害但需知晓）；BR-W03~W06 规则仍未定。

## 2026-11-29 FR-107/108 充值与提现（同步受理 + 存管通道）

### 接口与规则
- `itxinfei-finance-account` 新增两个端点：`POST /account/l/recharges`、`POST /account/l/withdraws`，返回统一 `FundRecordDTO`（id/requestNo/amount/status/createDate/remark）。
- 充值：校验本人已绑卡（BR-W01，经用户中心内部端点 `/l/bank-cards/by-consumer/{consumerId}` 取卡）、金额合法、单笔限额（默认 5 万）、支付密码（FR-105）；生成请求号后调存管 `/trans/recharge-details`，按同步结果落 `recharge_record` 并写 `account_flow` 收入流水。
- 提现：在充值校验基础上增加支付密码 + 短信双重验证（BR-W03 口径，标注待定）、存管可用余额校验（查询失败按不足拒绝，fail closed）、单日累计限额（默认 20 万，含待处理与成功），调 `/trans/withdraw-details` 并写支出流水；手续费按 `withdraw.fee-rate`（默认 0，BR-W04 待定）。
- 状态机沿用 `CALLBACK_STATUS`：0 待处理 / 1 成功 / 2 失败（新增 `REMARK` 列记失败原因），避免另立状态列造成两套口径；`REQUEST_NO` 加唯一索引作幂等键。
- 新增客户端：`DepositoryClient`（充值/提现指令 + 余额查询，禁用自动跟随重定向并从 Location 解析存管 code）、`BankCardQueryClient`（内部卡查询）；`ConsumerProfileClient` 复用。
- 新增错误码 `E_130701`~`E_130707`；新增 `RechargeCmdDTO`/`WithdrawCmdDTO`/`FundRecordDTO`。
- 安全口径修正：`/account/my/**`、`/account/l/recharges`、`/account/l/withdraws` 显式要求 `SCOPE_read`，避免落入 `anyRequest().authenticated()` 的弱校验。

### 验证与未完成
- 新增 `FundServiceTest` 9 例（成功入账、存管拒绝留痕、他人卡拒绝、超限、资料缺失、提现成功/余额不足/超日限、支付密码异常透传），`itxinfei-finance-account` 非上下文单测 27 例通过、`itxinfei-finance-consumer` 全量 59 例通过；全仓 `mvn clean install -DskipTests` BUILD SUCCESS。
- 未完成（如实标注）：异步通知消费（RocketMQ）与补偿查询已另行落地，见上段「FR-107/108 异步通知闭环」；BR-W03~W06 规则未定，限额/费率为可配置默认值；存管为模拟通道且验密明文（`UserServiceImpl.verifyPassword` 明文比对），真实银行通道需改为跳转/签约模式；未做运行时联调（Apollo 是否已配 `depository.url`、`consumer.url`、网关路由与 JWT scope）。

## 2026-11-29 FR-105 支付密码（设置/修改/校验/找回 + 错误锁定）

### 接口与规则
- `itxinfei-finance-account` 按需求接口设计落地四个端点：`POST /my/pay-password`（首次设置）、`PUT /my/pay-password`（修改，需原密码）、`POST /my/pay-password/verify`（校验）、`POST /my/pay-password/reset`（找回）。
- 新增加密口径：支付密码使用 BCrypt（`PasswordEncoderConfig` 提供的 Bean），与登录密码的 MD5+salt（`PasswordUtil`）并存不换算；「不得与登录密码相同」用 `PasswordUtil.verify` 反向校验明文。
- 密码规则：6 位数字、两次输入一致；连续错误 5 次锁定 60 分钟。设置/修改/校验共用同一验密入口累计错误，避免绕过 verify 接口尝试。
- 找回为双因子：姓名+证件号须与用户中心留档一致（经新增 `ConsumerProfileClient` 调 consumer `/l/currConsumer/{mobile}`，查不到即拒绝），再校验短信验证码（复用 `SmsService.verifySmsCode`）；成功后清空错误计数与锁定时间。
- 数据变更：`account` 表新增 `PAY_PASSWORD`/`PAY_PWD_ERROR_COUNT`/`PAY_PWD_LOCK_TIME` 三列，迁移脚本幂等（逐列查 `information_schema`）；实体与 `@TableField` 同步。
- 新增错误码 `E_130601`~`E_130609`（未设置/已设置/错误/锁定/与登录密码相同/两次不一致/原密码错误/实名不匹配/格式错）。

### 验证与未完成
- 新增 `PayPasswordServiceTest` 13 例（BCrypt 存储、重复设置、格式、一致性、与登录密码相同、成功清零、未设置拒绝、5 次锁定、锁定期间拒绝、修改成功/原密码错、实名不匹配、找回清状态），`itxinfei-finance-account` 非上下文单测 18 例通过；全仓 `mvn clean install -DskipTests` BUILD SUCCESS。
- 未完成（如实标注）：`XfjrAccountServiceTests.contextLoads` 依赖 Seata TC（报 `service.vgroupMapping.default_tx_group configuration item is required`），已回装基线 itxinfei-finance-api 复跑确认改动前同样失败，属环境限制而非本次回归；未做运行时联调（Apollo 是否已配 `consumer.url`、网关 `/account/**` 路由、JWT scope）；找回依赖 `itxinfei-finance-sms` 服务在线，联调时需先起该服务。

## 2026-11-28 FR-104 绑卡与解绑（consumer 域落地）

### 接口与规则
- `itxinfei-finance-consumer` 新增四个 C 端接口：`POST /bank-cards`（绑卡）、`POST /bank-cards/q`（校验）、`GET /bank-cards/card-number/{cardNumber}`（按卡号查本人卡）、`DELETE /my/bank-cards/{id}`（解绑）。仅要求登录令牌 + 本人归属，不挂 RBAC 权限码（RBAC 面向管理端）。
- 绑卡规则顺序：非空校验 → 卡号 Luhn 校验 → 取当前登录用户 → 预留手机号必须与账户预留手机一致 → 全局重复卡拒绝 → 同一用户上限 3 张 → 落库置 `STATUS_IN` 并回写 `consumer.is_bind_card=IN`；对外返回脱敏 DTO（卡号保留后 4 位、手机号前 3 后 4），内部判重仍用明文。
- 解绑：卡片不存在报 `E_140601`、非本人报 `E_140602`；冻结资金拦截为 **fail closed**——存管余额查询失败或 `freezeAmount>0` 均拒绝（`E_140604`）；删卡后若剩余可用卡为 0 且 `is_bind_card=IN` 则置回 `OUT`。
- 新增错误码 `E_140601`~`E_140606`（不存在/非本人/超上限/有冻结资金不可解绑/卡号校验未通过/已绑定）；新增 `BankCardBindDTO`、`CardVerifyResultDTO`（`pass()` / `reject()` 静态工厂）。
- `verify` 为本地弱校验（Luhn + 预留手机号一致 + 实名校验），真实银行四要素通道缺失时返回带原因的结论对象而非抛错。

### 复用与回归
- 存管余额查询从 `ConsumerController` 下沉为 `depository/BalanceQueryClient`（`/balance-details/{userNo}`，失败返回 null），供冻结校验与余额展示共用；`getBalance`/`getMyBalance` 改为委托 service。
- `BankCardService` 采用新坐标 `com.baomidou.mybatisplus.spring.service.IService`，保留原有 `getByCardNumber`/`getByConsumerId`（避免破坏既有调用），新增本人维度 `getMyCardByNumber`。
- 文档同步：需求文档 FR-104「承载服务」由 itxinfei-finance-account 修正为 itxinfei-finance-consumer 并加落地状态；规划文档 I-09 与 1.2.2 表状态更新（`bank_card` 转为在用、RBAC 六表与 `depository_record` 转在用）。

### 验证与未完成
- `BankCardServiceTest` 新增 10 例（含脱敏、Luhn 拒绝、手机号不一致、上限 3 张、重复卡、verify 结论、解绑他人卡、冻结拒绝、余额查询失败 fail closed、最后一张卡回置标记），`itxinfei-finance-consumer` 全量单测 59 例通过；全仓 `mvn clean install -DskipTests` BUILD SUCCESS。
- 未完成（如实标注）：未做运行时联调（网关 `/consumer/**` 路由、Apollo 转发、真实 JWT 声明）；四要素校验无真实银行通道，仅本地规则；BR-B03「未结清应收不可解绑」的口径标注待定，当前只按冻结金额判定；未接默认卡设置（需求 AC1 提及，未在本轮实现）。

## 2026-11-28 RBAC 权限闭环与操作审计生效（I-11）

### 权限校验（唯一真值：p2p_consumer RBAC 六表）
- `itxinfei-finance-consumer` 新增 `@RequirePrivilege("权限码")` 注解与 `PrivilegeGuardAspect`：JWT mobile → itxinfei-finance-account 查账号 ID（`AccountResolver`，Guava 缓存 5 分钟）→ `RbacService.hasAuthority`（结果缓存 5 分钟）；任一环缺失即拒绝（fail closed）。
- `GET /m/consumers` 挂 `consumer:user:list`；角色/账号授权接口分别挂 `rbac:role:list|write`、`rbac:account:list|bind`。
- 原 `/api/v1/menus?accountId=` 可被前端任意传参越权读他人菜单，替换为 `/api/v1/my/menus`（按登录令牌解析账号）。
- `itxinfei-finance-account` 新增内部端点 `GET /l/accounts/by-mobile`（`/l/**` 已 permitAll）支撑账号解析。
- `itxinfei-finance-uaa` 移除 `IntegrationUserDetailsAuthenticationHandler` 中硬编码的演示权限（admin→p1/p2、xufan→p3/p4）与 payload，避免出现第二套权限口径。

### 操作审计
- 新增 `@OperationAudit` 注解与 `OperationAuditAspect`：成功记 `SUCCESS`、异常记 `FAIL:<摘要>`，操作人取 JWT mobile、IP 取 `remoteAddr`、目标含「类.方法(参数摘要)」（截断 200 字符）；审计写库失败只记日志，不影响业务主流程。
- 角色创建/更新、账号角色绑定三个写接口已挂注解，`operation_log` 由死代码转为自动落库。

### 前端与管理数据
- `itxinfei-finance-manager` 登录后拉取授权菜单（`/consumer/api/v1/my/menus`），侧边栏按 `meta.menuUrl` 显隐；路由 `/consumerAdmin/users` 标记 `menuUrl`。菜单接口失败时清空授权集合（无授权即隐藏）。
- `docs/sql/new_service_sql/p2p_consumer_rbac.sql` 补齐权限点（5 个）、菜单（2 条）与 admin 角色绑定、账号绑定（沿用既有 accountId=1129286208275427330），全部幂等。

### 验证与未完成
- `itxinfei-finance-consumer` 全量单测 49 例通过（新增权限切面 7 例、审计切面 4 例）；`mvn clean install -pl itxinfei-finance-api,itxinfei-finance-account,itxinfei-finance-consumer,itxinfei-finance-uaa` BUILD SUCCESS；`npm run build:prod` 与 `ui:check` PASS。
- 未完成：未在运行环境联调（JWT scope 是否含 read、网关 `/consumer/**` 路由与 Apollo 转发规则需实机确认）；真实账号与 `account_role` 绑定需在环境核对后调整种子数据。

## 2026-11-28 管理后台样板（I-11，部分落地）

### 设计规范与令牌
- `itxinfei-finance-manager` 新增 `DESIGN.md` 作为视觉唯一依据（运营后台 Operate 模式、Element Plus 只改 `--el-*`、间距阶梯、五态要求），并把 `src/tokens.css` 色值对齐 Element Plus 蓝阶（#409EFF 体系）。
- `main.js` 接入 `tokens.css` 与 `theme/lib-bridge.css`（仅覆盖组件库变量）；新增样式守卫 `npm run ui:check` / `ui:baseline`（`scripts/ui-style.mjs` + `stylelint.ui-guard.mjs`，违规指纹对比存量基线，内联 style 与直写表格数只降不升）。

### 通用列表骨架
- 新增 `src/components/TableList/index.vue`：表格 + 分页 + 加载/空/错三态统一提供，页面只写列定义与筛选区；支持 `page-sizes` 为空时退化为不含每页条数选择器的布局。
- lend、loan 两个存量页迁入该组件，去掉各自重复的表格壳与分页；顺带清掉两处裸 `margin-top` 像素值，样式违规由 7 处降至 5 处并下调基线。

### 用户管理页与接口
- `itxinfei-finance-consumer` 新增 `GET /m/consumers` 分页查询：mobile 模糊、userNo 精确、status 精确，pageSize 上限 200，按主键倒序；返回 `PageVO<ConsumerDTO>`。
- `itxinfei-finance-manager` 新增「用户管理」页（`src/views/user/index.vue`）：筛选区 + 列表 + 详情抽屉，五态齐全，手机号与身份证号脱敏展示；路由 `/consumerAdmin/users`（并修正 consumerAdmin 原指向不存在路径的 redirect）。
- 新增单测 5 例（参数归一化、空结果短路、筛选条件透传）通过；`itxinfei-finance-consumer` 全量 38 例通过。前端 `npm run build:prod` 构建成功、`npm run ui:check` PASS。

### 未完成（如实标注）
- RBAC 权限校验与操作审计未接：六表仍零引用，`/m/**` 目前只有令牌校验，没有角色/菜单/数据权限；后续专题需闭环。
- 页面视觉仅在构建层验证，未做真机截图走查（桌面/手机宽度）。

## 2026-11-28 安全加固（关闭 I-01 / I-02）

### 鉴权
- **关闭 I-01**：网关不再把 JWT 拆成 `jsonToken` 经 query 参数透传，只校验令牌并放行；consumer / repayment / transaction / account / content-search / depository-agent / risk / reconciliation / file / message / statistics 共 14 个服务接入本地 JWT 校验（`/my`、`/m`、`/api` 需 `SCOPE_read`，`/l/**` 暂放行）。
- 新增 `itxinfei-finance-api` 的 `JwtUserContext`，统一从安全上下文的 `Jwt` 声明还原登录用户，替代各服务自写的 `TokenInterceptor`。
- **FR-130 AC5 骨架**：Feign 调用在 `itxinfei-finance.internal-client.enabled=true` 时自动携带内部客户端令牌（client_credentials，内存缓存），服务端 `/l/**` 同步收敛为需 `SCOPE_read`；默认关闭，client-secret 只允许 Apollo / 环境变量注入，不写死在代码库。

### 认证中心
- **关闭 I-02**：删除约 670 行从未启用的 JDBC 客户端死代码（7 个类）；注册客户端改用 SAS `JdbcRegisteredClientRepository`（表 `oauth2_registered_client`），密钥由 `{noop}` 明文改为 BCrypt，启动时幂等播种 admin / h5 / internal 三个客户端。
- 新增 `POST /logout`：access token 按 jti 写入 Redis 黑名单，可选连带吊销 refresh token；`/oauth2/revoke`、`/oauth2/introspect` 为 SAS 自带端点。
- JWT 签名密钥持久化到 `itxinfei-finance.jwt.key-path`（默认 `${user.home}/.itxinfei-finance/jwt-signing-key.json`），首次启动自动生成；服务重启不再让全部已签发 access token 失效。

### 修复与脚本
- itxinfei-finance-depository `application.yml` 删除重复的 `apollo.bootstrap` 键（Spring Boot 4 严格 YAML 解析下该服务无法启动）。
- 建表脚本切换为 `oauth2_registered_client`；新增迁移脚本 `docs/sql/p2p_sql/migration/2026-11-28-oauth-client-jdbc.sql`。
- `.gitignore` 补充忽略 `.cursor/`、`.trae/` 工具规则目录。

### 建表与代码引用对照（I-10 已关闭）
- 全仓库扫描 `itxinfei-finance-init.sql` 的 25 张表与 Java 实体/Mapper/XML 引用，结论入档规划文档 1.2.2：零引用表均有明确归属（FR-104 绑卡、FR-107/108 充值提现、FR-102 证件、I-07 分片表、I-11 RBAC），**保留不删**并约定后续功能复用、禁止另建同名新表。
- 澄清 `project_0/1`、`tender_0/1`、`claim_0/1` 的两段 DDL 分属 `p2p_transaction_0/1`（脚本内 `Use p2p_transaction_1;` 分隔），不是重复定义，不做去重。
- `DepositoryRecord` 补显式 `@TableName("depository_record")`，去掉对 MyBatis-Plus 默认命名规则的隐式依赖。

### 账户账变流水（I-09 / FR-106，部分落地）
- 新建 `account_flow` 表（DDL：`docs/sql/new_service_sql/2026-11-28-account-flow.sql`，BIZ_NO 唯一键做幂等）、实体与 Mapper（聚合 SQL 汇总笔数/收入/支出/最近余额快照）。
- `itxinfei-finance-account` 新增 `GET /my/account`、`GET /my/account/records`（类型 + 时间范围分页，pageSize 上限 200）；当前登录用户由 JWT 的 mobile 映射 account 标识。
- 资产口径为平台侧账变汇总（平台不接触资金，真实余额在存管域）；`/my/recharges`、`/my/withdraws` 待 FR-107/108 充值提现链路落地后接入，FR-105 支付密码、FR-104 绑卡本轮未启。
- 新增单测 5 例通过；模块原有 `XfjrAccountServiceTests.contextLoads` 需真实数据源，本机环境未跑通（既有问题，非本次引入）。

### 存管通知留痕（I-12 已关闭）
- 复核：原判断“仅存 Redis”不成立——`depository_record` 早已落库，Redis 仅承担 10s 幂等锁；真实缺口是异步回调不留原始报文、时间，且只更新旧 `REQUEST_STATUS`。
- 新增 `depository_notify_log` 表（DDL：`docs/sql/new_service_sql/2026-11-28-depository-notify-log.sql`）、实体与 Mapper，`DepositoryRecordService.saveNotifyLog` 在回调改状态前落库；留痕失败只告警，不影响回调主流程。
- `modifyRequestStatus` 同步写 FR-134 的 `STATUS`（SUCCESS/FAIL），消除同一笔指令两套状态口径。

### 网关限流启用就绪（I-08，S1~S4 完成、S5 未做）
- 依赖：`sentinel-spring-cloud-gateway-adapter` / `sentinel-datasource-apollo`（本地仓库不可得，且不适配 WebFlux）改为 `sentinel-spring-webflux-adapter` + `sentinel-parameter-flow-control` + `sentinel-transport-simple-http`，版本 1.8.10 → 1.8.9（本地可得）。
- 新增 `SentinelRateLimitFilter`：资源名取路径首段，热点参数取 `X-Consumer-Id`（缺失回退客户端 IP），命中 FlowRule/ParamFlowRule/DegradeRule 返回 429。
- 新增 `SentinelRuleApolloDataSource`：监听 Apollo 命名空间 `sentinel-rule` 的 `rules` 键，实时下发三类规则；解析失败保留上一份有效规则。
- 开关 `itxinfei-finance.sentinel.enabled: false` 默认关闭；Apollo 示例规则见 `docs/sql/Apollo_sql/sentinel-rule-rules.example.json`。本机无完整运行环境，未做真实压测。

### 分库分表启用就绪（I-07，P1 就绪未启用）
- 根 pom 的 ShardingSphere 依赖由 `shardingsphere-jdbc-core-spring-boot-starter`（本地仓库不可得）改为 `shardingsphere-jdbc` + `shardingsphere-sharding-core` 5.5.3；不依赖 starter 自动装配，避免 Spring Boot 4 兼容风险。
- `itxinfei-finance-transaction` 新增 `ShardingDataSourceConfiguration`：仅 `itxinfei-finance.sharding.enabled=true` 时加载，构建 `ShardingSphereDataSource`（HikariCP × 2），按 `CONSUMER_ID % 2` 路由到 `p2p_transaction_0/1`，分片表 `project/tender/claim` 各 `_0/_1` 且为绑定表组；默认关闭，关闭时链路与升级前一致。
- `application.yml` 增加 `itxinfei-finance.sharding.enabled: false` 与启用前置条件说明（Seata 联调、分片库 undo_log 验证）。
- 未完成项已在规划文档如实标注：本机无 MySQL/Apollo 环境，未做真实路由执行验证，也未与 Seata AT 联调；灰度双写属专题四 P2。

### 存管职责边界（I-03 已关闭）
- `itxinfei-finance-depository` 从根 `pom.xml` 聚合中移出，改为独立构建单元（主工程 `mvn install` 不再包含它）；目录保留，`mvn install -f itxinfei-finance-depository/pom.xml` 单独构建。
- 核实其 pom 无 eureka-client 依赖、事实不注册业务 Eureka；端口 55010、库 `p2p_bank_depository`、调用方仅 `itxinfei-finance-depository-agent` 经 Apollo `depository.url` 访问。
- 新增 `docs/存管系统说明.md`：外部系统定位、边界表、独立构建启动步骤、迁移真实存管步骤；README 与规划文档 4.13 同步。

### 前端编译产物复核（I-18）
- 核实 `itxinfei-finance-front-h5/unpackage/` 与 `dist/` 均已在仓库根 `.gitignore` 中，`git ls-files` 确认未被跟踪，产物“含旧代码”描述不成立，口径调整为“产物不入库”。
- 可执行构建入口确认为 `itxinfei-finance-front-h5/my-project`（uni-app + vue-cli-service），命令 `npm run build:h5`；本次尝试 `npm install` 在本机两次卡死（无 CPU 占用、无 node_modules 产出）后终止，构建验证未完成，待本地 npm/HBuilderX 环境具备时执行。

### Apollo 种子清理（I-17 已关闭）
- 新增 `docs/sql/Apollo_sql/migration/2026-11-28-apollo-seed-cleanup.sql`：删除拼写错误的 `elaticjob.*` 过期键、`rocketmq.producer.group` 旧前缀改为 `itxinfei-finance-transaction`、两个历史公网库地址回收为 localhost:3306、name-server 统一 127.0.0.1:9876。只改当前生效配置，dump 原文与历史快照不动。

### 检索（I-06 已关闭）
- itxinfei-finance-content-search 移除 `elasticsearch` 7.2.0 与 HLRC 7.2.0，改用 `org.elasticsearch.client:elasticsearch-rest-client` 9.5.7（对齐 ES 9.5.7 服务端），配置项 `itxinfei-finance.es.host` 新增 localhost:9200 默认值。
- `ProjectIndexServiceImpl` 重写为 JSON 直构 DSL（bool/range/term/match + 排序分页），响应解析改用 fastjson2；删除不存在的索引文档按幂等成功处理。
- 因离线仓库缺 `rest5-client` / `elasticsearch-java` 9.4.9，未采用 `co.elastic.clients` 官方 Java Client（已在规划文档注明，后续有网可平滑迁移）。

### 分布式事务（I-04 / I-05，进行中）
- `itxinfei-finance-api` 新增 `SeataFeignInterceptor`：Feign 出站透传 Seata XID（`TX_XID`），使下游 AT 分支挂到同一全局事务；未开启事务时不注入任何头。自动装配条件为 classpath 存在 Seata。
- 新增 undo_log 建表迁移脚本 `docs/sql/p2p_sql/migration/2026-11-28-seata-undo-log.sql`（覆盖 6 个业务库，执行时机须早于加注解）。
- `transaction.createTender`（投标）、`projectsApprovalStatus`（发标审批）、`loansApprovalStatus`（放款）与 `repayment.executeRepaymentOne`（单笔还款预处理）纳入 `@GlobalTransactional(rollbackFor = Exception.class)`；Seata 注解 import 统一到 `org.apache.seata.*` 新坐标。
- 还款定时任务改为逐笔独立全局事务（自注入代理调用），单笔失败不中断整批。
- `consumer.createConsumer`（开户绑卡）纳入 `@GlobalTransactional(rollbackFor = Exception.class)`；存管异步回调 `modifyResult` 仍为本地事务（回调与原事务非同一请求，需幂等保证）。
- 修复 `repayment.confirmRepayment` 重复消费会重复插入 `receivable_detail` 的问题（新增按库内最新状态的幂等判断）；补齐全量资金写路径扫描结论（规划文档 1.2.1 节）。
- 澄清 I-05：`cancelRegister` 本就有真实删除逻辑，AT 模式下回滚由 undo_log 自动完成，confirm/cancel 保留用于人工修复并加注说明。

### 验证
- `mvn clean install -DskipTests` 全量通过；uaa 18 例、itxinfei-finance-api 6 例、transaction 33 例、consumer 33 例、gateway 4 例等单测通过。
- itxinfei-finance-account、itxinfei-finance-depository 各 1 例失败为既有环境缺陷（Seata 分组配置缺失、MyBatis 装配），基线复跑确认与本次改动无关。

## 2026-11-25 基线升级
- JDK 25 与中间件镜像定版：ES 9.5.7 / Nacos 3.3.0 / Redis 8.10.3；中间件地址统一指向 192.168.20.88。
- Spring Boot 4.1.1 → 4.1.3；Spring Cloud 2025.1.3 → 2025.1.4；mybatis-plus 3.5.18.1、springdoc 3.2.1、lombok 1.18.48。
- 服务名与 Apollo 应用名统一 `itxinfei-finance-*` 前缀；模块目录去掉 service 后缀；Apollo 包路径对齐 `com.itxinfei.finance`。
