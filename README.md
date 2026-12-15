<div align="center">

<h1>Meowkotoba（喵言叶）</h1>

<p><strong>为多语言学习打造的跨端应用工程</strong></p>

<p>
  基于 Kotlin Multiplatform、Compose、Kobweb 与 Ktor，
  规划支持移动端与 Web 端学习，并以账号和同步服务连接个人学习数据。
</p>

<p>
  <a href="README.md">简体中文</a>
  ·
  <a href="README.en.md">English</a>
</p>

<p>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Android" src="https://img.shields.io/badge/Android-Compose-3DDC84?logo=android&logoColor=white">
  <img alt="Web" src="https://img.shields.io/badge/Web-Kobweb-4285F4">
  <img alt="Server" src="https://img.shields.io/badge/Server-Ktor-087CFA">
  <img alt="Database" src="https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-blue.svg"></a>
</p>

</div>

> Meowkotoba 目前处于**工程骨架阶段**。下文会区分已具备的代码结构与仍待实现的产品能力；登录、数据持久化、真实跨端同步等功能尚未完成。

## 项目简介

**Meowkotoba（喵言叶）** 是一个面向个人语言学习的跨端项目。目标是让学习者使用同一账号，在移动端与网页端持续学习，并将学习记录、复习进度与统计数据同步到各端。

学习内容不限定于某一种语言，长期方向包括单词和卡片复习、课程或练习、学习统计，以及类似 GitHub Contributions 的每日学习打卡记录。当前仓库优先建立可扩展的工程边界，还不是可直接使用的完整学习产品。

## 目标与当前状态

| 能力 | 当前状态 | 说明 |
| --- | --- | --- |
| Android 应用 | 入口骨架 | 已建立 Compose Activity；尚未接入完整导航、页面和平台存储 |
| Web 应用 | 可构建的最小站点 | 使用 Kobweb；当前页面仅用于确认工程入口 |
| 共享模型 | 初步建立 | 定义学习事件、复习状态、每日汇总及同步 DTO |
| 学习领域逻辑 | 初步建立 | 提供 SRS 调度器和基础测试；算法是可替换的 MVP 起点 |
| 服务端 | API 骨架 | Ktor 启动、JWT 插件、健康检查和同步路由已建立 |
| 数据库 | 模型与迁移草案 | 提供 PostgreSQL Compose 配置和首版 Flyway SQL；服务启动尚未接通数据库 |
| 登录与账号 | 未实现 | 注册、登录、刷新与退出路由目前为占位响应 |
| 跨端数据同步 | 未实现 | 共享协议与编排边界已建立，尚无持久化 outbox 和真实 Repository |
| 学习面板与打卡 | 规划中 | 数据模型预留每日汇总，尚无统计服务和用户界面 |

## 架构概览

~~~text
┌────────────────────────────────────────────────────────────┐
│                         客户端                               │
│                                                            │
│  Android / Compose                 Web / Kobweb             │
│          └──────────────┬──────────────┘                   │
│                         │                                  │
│  core-data → core-domain → core-model                      │
│       ↑                                                    │
│   core-sync                                                 │
│                         │                                  │
└─────────────────────────┼──────────────────────────────────┘
                          │ HTTPS + JWT（目标协议）
┌─────────────────────────▼──────────────────────────────────┐
│                       Ktor Server                           │
│                  routes → service → repository              │
│                         │                                  │
│                       Exposed                              │
└─────────────────────────┼──────────────────────────────────┘
                          │
┌─────────────────────────▼──────────────────────────────────┐
│                      PostgreSQL                             │
│      users · learning_event · review_state · daily_summary  │
└────────────────────────────────────────────────────────────┘
~~~

上图描述的是**目标职责与数据流**，不代表每一条链路都已经实现。已提交代码中，核心模块具备 JVM 和 JavaScript 目标；Android 应用暂时是单独的 Android Compose 模块，不属于当前共享模块的编译目标。

### 依赖方向

~~~text
androidApp / webApp
        │
        ├── core-data ──→ core-domain ──→ core-model
        │
        └── core-sync ──→ core-data 抽象

server ─────────────────→ core-model
~~~

- core-model 只承载客户端和服务端共同使用的数据结构。
- core-domain 放置可跨平台测试的学习规则，不依赖 UI、HTTP 或数据库。
- core-data 定义客户端 Repository 边界；本地缓存与远端 API 的具体实现按平台接入。
- core-sync 通过 Repository 抽象编排同步，不直接处理 HTTP 或平台数据库。
- server 只共享协议模型；服务端的路由、业务服务与持久化实现独立演进。

## 模块结构

~~~text
meowkotoba/
├── shared/
│   ├── core-model/       # DTO、学习事件、复习状态、同步协议
│   ├── core-domain/      # SRS 调度和纯业务规则
│   ├── core-data/        # 客户端 Repository 接口
│   └── core-sync/        # 同步编排入口
├── androidApp/           # Android Compose 应用入口
├── webApp/               # Kobweb + Compose HTML Web 应用
├── server/               # Ktor API 与服务端边界
│   └── src/main/resources/
│       ├── application.conf
│       └── db/migration/ # Flyway SQL 迁移
├── docker-compose.yml     # 本地 PostgreSQL 服务
└── README.en.md           # English documentation
~~~

## 技术栈

| 层级 | 当前选型 | 用途 |
| --- | --- | --- |
| 共享语言与业务 | Kotlin Multiplatform | 共享 DTO、领域逻辑和数据接口 |
| Android | Jetpack Compose | Android 原生客户端界面 |
| Web | Kobweb + Compose HTML | Kotlin/Compose 驱动的 Web 客户端 |
| API 服务 | Ktor | HTTP API、认证和同步端点 |
| 持久层方向 | Exposed + HikariCP | PostgreSQL 访问与连接池；尚未接通 |
| 数据库与迁移 | PostgreSQL + Flyway | 账号、学习事件、复习状态和每日汇总 |
| 序列化 | kotlinx.serialization | 跨端 DTO 与 JSON 协议 |

## 本地运行

### 环境要求

- JDK 21
- Git
- Node.js 会由 Kotlin Gradle 插件按需管理
- Android Studio 与 Android SDK（仅构建 Android 应用时需要）
- Docker（仅启动本地 PostgreSQL 时需要）

仓库附带 Gradle Wrapper。Windows 使用 gradlew.bat，macOS/Linux 使用 ./gradlew。

### 构建与测试

构建共享模块、Web 与 Ktor Server：

~~~bash
./gradlew build
~~~

Windows PowerShell：

~~~powershell
.\gradlew.bat build
~~~

在已安装并配置 Android SDK 的环境中，将 Android 模块加入 Gradle 项目并构建：

~~~bash
./gradlew -PincludeAndroid :androidApp:assembleDebug
~~~

### 启动 Web 与服务端

先在一个 PowerShell 终端启动网页端：

~~~powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location E:\Meowotoba
.\gradlew.bat :webApp:kobwebStop
.\gradlew.bat :webApp:kobwebStart
~~~

网页地址：http://localhost:8081

再打开另一个 PowerShell 终端启动后端：

~~~powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location E:\Meowotoba
.\gradlew.bat :server:run
~~~

后端默认监听端口：8082。

### 启动 PostgreSQL

~~~bash
docker compose up -d postgres
~~~

Compose 文件中的默认数据库凭据仅供本地开发。当前服务端尚未创建数据库连接或自动运行 Flyway 迁移；不要将这份配置直接用于生产部署。

## 数据与同步设计方向

服务端数据库的首版迁移包含四类核心数据：

- users：账号标识与密码哈希。
- learning_event：按用户与客户端序号幂等去重的学习事件。
- review_state：每张卡片当前的间隔重复状态。
- daily_learning_summary：按用户和日期聚合的学习时长、完成卡片数、经验值和准确率。

计划中的同步协议包括：

| 方法 | 端点 | 目标职责 |
| --- | --- | --- |
| POST | /api/v1/sync/push | 推送本地待同步事件 |
| GET | /api/v1/sync/pull?since={version} | 按服务端版本获取复习状态变化 |
| GET | /api/v1/sync/bootstrap | 首次登录时获取账户初始数据 |

目标流程是客户端先将业务变更写入本地事务与 outbox，再按序推送；服务端对事件幂等处理、更新派生状态和每日汇总；客户端随后拉取服务端变更。具体冲突规则、版本游标、离线重试与鉴权细节仍需在功能实现时补齐并测试。

## 配置与安全

- JWT secret 和数据库连接支持通过环境变量覆盖，配置入口为 server/src/main/resources/application.conf。
- 当前仓库里的 JWT 默认 secret、数据库用户名与密码都是**开发占位值**。
- 示例服务端允许任意来源 CORS，只适用于本地骨架验证；生产环境应限制来源。
- 登录路由、密码哈希、refresh token 持久化和吊销机制尚未实现。
- 提交部署或公开环境前，应使用专用密钥与数据库账号，并通过密钥管理服务提供凭据。

## 开发约定

代码排版与注释遵循项目采用的 CODE_STYLE_GUIDE.md：按职责组织文件，关键文件说明职责与依赖，复杂流程分段呈现，注释说明设计意图，并尽量让纯领域逻辑可独立测试。

新增模块或跨层调用时，请同步更新本 README 的模块边界与状态说明。不要把规划中的能力描述成已经上线的功能。

## 后续建设顺序

1. 接通服务端配置、PostgreSQL 连接池与 Flyway 启动迁移。
2. 完成 users Repository、密码安全处理和认证生命周期。
3. 实现学习事件事务写入、同步幂等处理与每日汇总更新。
4. 为 Android 与 Web 接入本地存储、Ktor Client 和 outbox。
5. 建立学习卡片/练习、复习流程、统计面板与每日打卡页面。
6. 增加 API 集成测试、冲突测试和离线恢复测试，再逐步扩大 Android 共享目标。

## 许可

本项目采用 [Apache License 2.0](LICENSE) 开源协议。

你可以在遵守协议条款的前提下使用、复制、修改和分发本项目。分发修改后的文件时，请保留协议要求的版权、许可和归属声明。
