# 工程与协作指南

本文档记录本地开发环境前提、共享基础设施接入约定、本地启动入口与 Git / CI 协作规范。

## 1. 本地开发前置工具

- **JDK**：Java 21
- **构建工具**：Maven（优先使用仓库内的 Maven Wrapper，保证版本一致）
- **Node.js 与包管理**：Node.js LTS 与 `pnpm`

## 2. 本地运行与配置约定

- **后端默认端口**：`8080`
- **本地私有配置**：放在 `backend/shiori-app/config/application-dev.yml`（已被 `.gitignore` 忽略）；同目录下维护不含真实密钥的模板文件 `application-dev.example.yml`，`dev` profile 启动时通过 `spring.config.import` 自动加载。
- **常用本地入口**：
  - 后端全模块编译与打包校验（在 `backend/` 下）：`./mvnw clean verify`
  - 后端本地启动（在 `backend/` 下）：`./mvnw -pl shiori-app spring-boot:run`
  - OpenAPI 文档：`http://127.0.0.1:8080/swagger-ui.html`
  - 健康检查端点：`http://127.0.0.1:8080/actuator/health`
- **持续集成**：通过 GitHub Actions（`.github/workflows/ci.yml`）在推送或合入 `main` 时自动执行后端全模块 `clean verify`。

## 3. 基础设施接入与隔离约定

本地开发所需的 PostgreSQL、Redis、RabbitMQ、RustFS 统一复用本机 `/home/nep/01-Own/infra` 下管理的共享容器，本仓库不重复维护基础设施容器编排。

为避免与本机其他项目产生数据冲突，Shiori 接入共享基础设施时遵循以下隔离约定：

- **PostgreSQL**：使用独立的数据库实例（库名 `shiori`），表结构变更统一由 Flyway 迁移脚本管理。
- **Redis**：使用独立逻辑库（本地共享容器使用 DB `3`）并统一以 `shiori:` 作为 Key 前缀命名空间。
- **RabbitMQ**：本地开发接入默认 Virtual Host `/`（生产环境按需隔离独立 Virtual Host）。
- **RustFS**：使用独立双桶（公开只读桶 `shiori-public` 与私有受控桶 `shiori-private`，开启 Path-Style 访问；`dev` 环境启用自动初始化双桶策略、暂存区生命周期与 CORS），通过 AWS SDK v2 S3 协议接入。
- **敏感配置**：本地连接地址、账号密码与密钥统一通过未入库的本地配置文件或环境变量注入，严禁将真实凭证提交至 Git 仓库。

## 4. Git 协作规范

### 4.1 分支模型（GitHub Flow）

- `main` 为稳定主分支，保持可构建、可运行状态，不在 `main` 上直接进行日常功能开发。
- 所有任务均从最新 `main` 切出短生命周期分支，命名按变更性质使用前缀：
  - `feat/<topic>`：新功能开发
  - `fix/<topic>`：缺陷修复
  - `docs/<topic>`：纯文档新增或修订
  - `refactor/<topic>`：不改变外部行为的重构
  - `chore/<topic>`：构建、依赖、工具链与工程配置维护

### 4.2 提交规范

- 采用 **Conventional Commits + 中文简短摘要** 单行格式：`type(scope): 中文简短摘要`（无明确模块范围时可省略 `(scope)`，如 `docs: 初始化项目概览与工程指南`）。
- 常用 `type`：`feat`、`fix`、`docs`、`refactor`、`chore`、`style`、`perf`、`test`。
- 坚持小步多次提交：每次提交只覆盖一个内聚且独立的逻辑单元，不将跨职责改动混入同一提交。

### 4.3 合并与清理策略

- 分支开发与验证完成后，采用**普通合并（`git merge --no-ff`）**合入 `main`，保留分支上的小步提交记录并在主干历史中清晰呈现任务合入边界。
- 合并完成后删除已完成的本地与远程特性分支。
