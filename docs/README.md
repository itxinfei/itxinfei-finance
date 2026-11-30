# docs 目录索引

> 心飞金融（xfjr）P2P 平台文档与资料总目录。需求/规划文档保持独立，资源按类型归档。

## 对外入口

| 内容 | 链接 |
|------|------|
| 项目官网 | <https://itxinfei.github.io/wanxinp2p/> |
| 使用 Wiki | [wiki/](./wiki/) |
| 发行版 v3.0.0 | <https://gitee.com/itxinfei/xfjr/releases> |
| 二次开发 | [CONTRIBUTING.md](../CONTRIBUTING.md) |

## 核心文档
| 文件 | 说明 |
|------|------|
| [需求文档.md](./需求文档.md) | 目标态业务与功能需求基线（v4.2，配套《重构规划文档》） |
| [重构规划文档.md](./重构规划文档.md) | 现状→目标微服务架构演进路径（v1.2） |

## 资源归档
| 目录 | 内容 |
|------|------|
| `images/architecture/` | 技术架构、认证架构、P2P 模式、功能模块、OAuth2/JWT、Sentinel 规则常量、分布式任务调度等架构图 |
| `images/sequence/` | 充值/提现/身份认证/投标/还款/满标放款 时序图 |
| `images/flow/` | 业务流程与界面图：出借、发标、投标预览、登录、幂等性、到账、开户、注册登录流程 |
| `images/mq/` | RocketMQ 逻辑结构、可靠消息、确认还款（RocketMQ）相关图 |
| `images/brand/` | 品牌图（心飞为你飞） |
| `sql/` | 数据库脚本：Apollo 种子、存管/平台初始化 SQL、UAA、标的信息测试数据、mysql-es 配置 |
| `references/` | 参考资料与排障：限流规则、MySQL 时区报错、数据库清单、短信验证码服务使用指南 |
| `sms-service/` | 短信验证码服务运行包（jar + 启动脚本） |
| `archives/` | 归档压缩包（wanxinp2p-portal-master.zip） |

## 说明
- 图片/SQL/PDF 等资料已于目录整理时按类型归口，文件名未改动。
- 若需在某文档中引用图片，请更新相对路径至对应 `images/` 子目录。
