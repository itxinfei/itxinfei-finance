# Xinfei Finance (itxinfei-finance)

[中文](README.md) · English

Wealth management, lending, risk control and depository custody assembled into one internet-finance demo system. The engineering focus is distributed transactions, sharding and service orchestration; the business side recreates the P2P era that has already ended.

> This is a learning demo. It does not touch real money and offers no financial product. P2P lending was wound down in China in 2020; "lending" and "bidding" here exist only to reproduce the technical scenario.

## Domains

| Domain | Contents |
| --- | --- |
| Unified authentication | OAuth2 authorisation-code flow + JWT, password and SMS-code login |
| Unified account | Account opening, card binding, balance, credit rating |
| User centre | Profile, identity verification (Baidu AI), asset overview |
| Trading centre | Product management, bidding, full-amount disbursement |
| Repayment | Schedule generation, scheduled repayment, overdue handling |
| Depository proxy | Data exchange with the bank custody system |
| Full-text search | Multi-condition product search on Elasticsearch |

## Tech stack

JDK 25, Spring Boot 4.0.10, Spring Cloud 2025.1.1, ShardingSphere 5.5.3, Seata 2.6, RocketMQ 2.3.6, Apollo 2.5, Elasticsearch 9.5.7, MySQL 8.4, Vue 3

## Docs

Service list with ports, database layout, quick start and the pitfalls section are in the [Chinese README](README.md).

## License

Apache License 2.0 — see [LICENSE](LICENSE).
## Contact

Questions, bug reports, cooperation and commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="wechat-qr.jpg" alt="Xinfei WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)