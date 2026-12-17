<p align="center"><img src="docs/brand/banner.png" alt="ITXINFEI FINANCE" width="100%"/></p>

<h1 align="center">ITXINFEI Finance</h1>

<p align="center">
  <b>Wealth management, lending, risk control and depository custody assembled into one internet-finance demo system</b><br/>
  Focused on distributed transactions, sharding and service orchestration; the P2P business only reproduces a technical scenario and touches no real money or financial product
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-finance/"><b>🌐 Website</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-finance/demo/admin/"><b>🖥 Admin Console</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-finance/demo/h5/"><b>📱 Client H5</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-finance/demo/advisor/"><b>👔 Advisor End</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-finance.pages.dev/"><b>🌐 Website</b></a> ·
  <a href="https://itxinfei-finance.pages.dev/demo/admin/"><b>🖥 Admin Console</b></a> ·
  <a href="https://itxinfei-finance.pages.dev/demo/h5/"><b>📱 Client H5</b></a> ·
  <a href="https://itxinfei-finance.pages.dev/demo/advisor/"><b>👔 Advisor End</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-finance" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-finance" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-finance/releases">Releases</a>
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

<p align="center">English · <a href="README.md">简体中文</a></p>

<p align="center"><sub>The demo sites use static mock data and are not connected to a real backend. Entry access code: <code>itxinfei</code> (same on Cloudflare and GitHub Pages); demo account <code>admin / 123456</code> is prefilled. The full microservices must be deployed locally per Getting started. GitHub Pages is the backup mirror.</sub></p>

<p align="center">
  <a href="#what-it-is">What it is</a> ·
  <a href="#domains">Domains</a> ·
  <a href="#services-and-ports">Services</a> ·
  <a href="#tech-stack">Tech stack</a> ·
  <a href="#getting-started">Getting started</a> ·
  <a href="#pitfalls">Pitfalls</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#license">License</a> ·
  <a href="#contact">Contact</a>
</p>

---

> This is a learning demo. It does not touch real money and offers no financial product. P2P lending was wound down in China in 2020; "lending" and "bidding" here exist only to reproduce the technical scenario.

## What it is

Wealth management, lending, risk control and depository custody form one internet-finance demo system. Technically it exercises distributed transactions, sharding and service orchestration; on the business side it recreates the P2P era that has already ended.

### 60 seconds: pain points → solutions

| Concern | How it is solved |
| --- | --- |
| Money flow spans multiple services and consistency is hard | Seata AT mode + RocketMQ transaction messages for distributed transactions |
| High transaction volume breaks a single database | ShardingSphere JDBC shards the transaction database |
| Rules (rate limiting / circuit breaking) require a release to change | Sentinel rules are hot-pushed from the Apollo config center |
| Scheduled tasks run repeatedly on multiple instances | ShedLock distributed scheduling lock |
| Want a complete financial microservice stack | Four domains (wealth / lending / risk / custody) with a unified gateway |

## What it trains

The hard part of a financial system is not CRUD, but these four things:

1. **A sum of money must never enter two accounts at once** — Seata AT + RocketMQ transaction messages as a double safeguard.
2. **Transaction data grows fast** — ShardingSphere horizontally splits the transaction DB into two by user ID.
3. **Multiple services must change state together** — a state machine drives transitions and skips nodes are forbidden.
4. **Reconciliation must balance** — the depository agent is an independent service; fund flow and business flow are recorded separately and differences are checked independently.

These four form the skeleton; everything else is business wrapping around them.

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

## Services and ports

| Service | Module | Port |
| --- | --- | --- |
| Registry | `itxinfei-finance-discover-server` | 53000 |
| Gateway | `itxinfei-finance-gateway-server` | 53010 |
| Unified auth | `itxinfei-finance-uaa` | 53020 |
| Unified account | `itxinfei-finance-account` | 53030 |
| User centre | `itxinfei-finance-consumer` | 53050 |
| Trading centre | `itxinfei-finance-transaction` | 53060 |
| Depository agent | `itxinfei-finance-depository-agent` | 53070 |
| Repayment | `itxinfei-finance-repayment` | 53080 |
| Search | `itxinfei-finance-content-search` | 54081 |
| Bank custody (simulated, external standalone build) | `itxinfei-finance-depository` | 55010 |

Common modules: `itxinfei-finance-common`, `itxinfei-finance-api`.

## Tech stack

| Layer | Stack |
| --- | --- |
| Foundation | JDK 25 + Spring Boot 4.0.10 + Spring Cloud 2025.1.5 |
| Registry | Eureka |
| Gateway | Spring Cloud Gateway + Sentinel 1.8.9 (rules sourced from Apollo) |
| Authentication | Spring Authorization Server 1.5 + JWT |
| Persistence | MyBatis-Plus 3.5.18.1 + Druid + MySQL 8.4 |
| Sharding | ShardingSphere 5.5.3 JDBC |
| Messaging | RocketMQ 2.3.6 (transaction / delayed / dead-letter messages) |
| Distributed transactions | Seata 2.6 (AT mode) |
| Scheduling | `@Scheduled` + ShedLock 7.10 |
| Configuration | Apollo 2.5 |
| Search | Elasticsearch 9.5.7 |
| API docs | springdoc-openapi 3.2.1 |
| Serialization | FastJSON2 2.0.66 + Jackson |
| Frontend | Admin console Vue 3 + Element Plus + Vite; mobile H5 uni-app |

## Key numbers

The figures below come from the README tech table and are verifiable (version / structure statistics, not load-test data):

- **4** business domains (wealth / lending / risk / custody)
- Stack **JDK 25 / Spring Boot 4.0.10 / Spring Cloud 2025.1.5**
- **14** middleware and frameworks (Eureka, Gateway, Sentinel, Seata, RocketMQ, ShardingSphere, Apollo, ES, etc.)
- Sharding with **ShardingSphere 5.5.3**, distributed transactions with **Seata 2.6**

## Database

| Database | Contents |
| --- | --- |
| `p2p_uaa` | OAuth2 clients, user credentials |
| `p2p_account` | Balance, credit rating, bound bank cards |
| `p2p_consumer` | Profile, identity verification |
| `p2p_transaction_0/1` | Transaction data, horizontally split by ShardingSphere |
| `p2p_repayment` | Repayment schedules, overdue records |
| `p2p_bank_depository` | Custody fund flow |
| `p2p_depository_agent` | Depository agent data |
| `p2p_reconciliation` | Reconciliation data |
| `p2p_undo_log` | Seata rollback log |

## Getting started

Requirements: JDK 25, Maven 3.9+, MySQL 8.4.13, Redis 8.10.3, RocketMQ 5.x, Apollo 2.x, Elasticsearch 9.5.7.

1. Create the databases.
2. Start Apollo and import its configuration.
3. Build.
4. Start services in order.

```bash
# 1. Create databases
mysql -u root -p < docs/p2p_sql/p2p_account.sql
mysql -u root -p < docs/p2p_sql/p2p_transaction_0.sql
# other scripts under docs/p2p_sql/

# 2. Start Apollo and import docs/Apollo_sql/p2p_apollo.sql

# 3. Build
mvn clean install -DskipTests

# 4. Start in order
java -jar itxinfei-finance-discover-server/target/itxinfei-finance-discover-server.jar
java -jar itxinfei-finance-uaa/target/itxinfei-finance-uaa.jar -Denv=dev -Dserver.port=53020
java -jar itxinfei-finance-account/target/itxinfei-finance-account.jar
java -jar itxinfei-finance-gateway-server/target/itxinfei-finance-gateway-server.jar -Denv=dev -Dserver.port=53010
```

Frontend:

```bash
cd itxinfei-finance-manager && npm install && npm run dev    # admin console
cd itxinfei-finance-front-h5                                   # uni-app, open with HBuilderX
```

## Pitfalls

- **All configuration lives in Apollo** — without importing it first the services fail with errors unrelated to configuration, which is easy to chase.
- **Startup order** — registry → auth → business services → gateway; wrong order leaves the gateway returning 503.
- **JDK 23+ annotation processing** — `-proc:full` is configured in the parent POM; keep it when splitting modules.
- **`itxinfei-finance-depository` is an external simulated system** — the bank-custody simulation was moved out of the main reactor (the root POM does not include that module); build it independently with `mvn install -pl itxinfei-finance-common` then `mvn install -f itxinfei-finance-depository/pom.xml`. It does not register with business Eureka and is accessed only by the depository agent via `depository.url`. See `docs/存管系统说明.md`.
- **Logs and health** — logs under `logs/`; health check at `/actuator/health`.

## Screenshots

> The following are real screenshots of the repository's online demo (`docs/demo/`, static mock data, no real backend), captured with Chrome on 2026-12-15 without retouching.

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="Admin console · dashboard" width="100%">
</div>

<p align="center"><sub>Admin console · dashboard</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="Admin console · application approval" width="100%">
</div>

<p align="center"><sub>Admin console · application approval</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-03.png" alt="Admin console · risk list" width="100%">
</div>

<p align="center"><sub>Admin console · risk list</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-04.png" alt="Admin console · repayment monitoring" width="100%">
</div>

<p align="center"><sub>Admin console · repayment monitoring</sub></p>

## Boundary

- This is a **technical demo** recreating the P2P era; the business model has been wound down and it is not investment or lending advice.
- No load-test report or performance figures are provided; the numbers above are version and structure statistics, not performance data.
- Infrastructure such as Apollo and the registry must be self-deployed; the repository contains no production credentials or keys.
- It is intended for learning distributed financial technology; a security audit and compliance assessment are required before any production deployment.

## License

Apache-2.0 — see [LICENSE](LICENSE) and [NOTICE](NOTICE).

## Contact

Questions, bug reports, cooperation and commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="wechat-qr.jpg" alt="ITXINFEI WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)
