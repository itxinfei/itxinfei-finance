# 心飞金融 · Wiki

面向使用者与二次开发者的操作手册。仓库 README 讲"这是什么"，这里讲"怎么跑起来、怎么上线、怎么改"。

## 入口

| 内容 | 链接 |
|---|---|
| 30 分钟跑起来 | [01-快速开始.md](./01-快速开始.md) |
| 部署与运维 | [02-部署与运维.md](./02-部署与运维.md) |
| 二次开发 | [03-二次开发.md](./03-二次开发.md) |
| 源码 | <https://gitee.com/itxinfei/itxinfei-finance> |
| 发行版 | <https://gitee.com/itxinfei/itxinfei-finance/releases> |
| 项目官网 | <https://itxinfei.github.io/itxinfei-finance/> · <https://itxinfei-finance.pages.dev/> |

## 适用读者

- 想本地跑一遍看效果：看 [01-快速开始](./01-快速开始.md)。
- 要部署到自己的服务器：先看 01，再看 [02-部署与运维](./02-部署与运维.md)。
- 想加功能或提 PR：先看 [03-二次开发](./03-二次开发.md)，再读仓库根目录 `CONTRIBUTING.md`。

## 一句话定位

理财、借贷、风控、银行存管四个域组成的互联网金融演示系统，技术上练分布式事务（Seata AT + RocketMQ 事务消息）、分库分表（ShardingSphere）和服务编排。**不接入真实资金**，P2P 业务概念仅用于还原技术场景。
