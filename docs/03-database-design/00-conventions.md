# 数据库与建表通用约定

本文档定义 Shiori 项目 PostgreSQL 数据库与 Flyway 建表迁移的通用基线约定。

---

## 1. 数据库与迁移管理

- 平台使用单一 PostgreSQL 逻辑库 `shiori`，所有表结构变更统一由 `shiori-app` 下的 Flyway 迁移脚本管理。
- 迁移脚本命名格式为 `V{版本号}__{下划线描述}.sql`；已执行的迁移脚本严禁就地修改，后续结构演进必须新增版本脚本。
- 跨模块表关联默认通过主键 ID 逻辑关联，按需使用冗余快照字段降低高频读链路关联成本。

---

## 2. 表、字段与索引命名

- 表名使用全小写下划线复数名词（如 `file_objects`），字段名使用全小写下划线。
- 主键统一使用 PostgreSQL 原生自增 `BIGINT GENERATED ALWAYS AS IDENTITY`（MyBatis-Plus 对应 `@TableId(type = IdType.AUTO)`）；对外响应 VO 中的主键与账号 ID 字段统一输出为 `String`。
- 约束与索引命名规范：
  - 唯一约束：`uk_<表名>_<语义>`
  - 普通索引与部分索引：`idx_<表名>_<语义>`
- 每条索引须对应明确的真实查询场景；涉及状态过滤的高频扫描优先使用 PostgreSQL 原生部分索引（Partial Index）压缩索引体积。

---

## 3. 枚举存储与字段长度兜底

- **语义化大写字符串枚举**：全项目枚举字段统一使用语义化大写字符串 `VARCHAR`（如 `'PUBLIC'`、`'AVAILABLE'`、`'USER'`），与 Java `Enum` 直接映射，保证直查数据库与日志排查的可读性。
- **字段长度适度放宽**：数据库字段长度与约束仅作底层存储兜底，适度宽于上层业务校验上限（例如业务校验原始文件名上限 255 字符时，表字段放宽至 `VARCHAR(512)`；枚举列放宽至 `VARCHAR(32)` 或 `VARCHAR(64)`），避免上层校验微调频繁触发 `ALTER TABLE`。

---

## 4. 时间字段与注释规范

- 全部时间字段统一使用 `TIMESTAMPTZ` 并存储 UTC 时间（Java 对应 `OffsetDateTime`）。
- 实体不继承公共父类，各表按需声明 `created_at` 与 `updated_at`（默认 `CURRENT_TIMESTAMP`，应用层由 MyBatis-Plus `MetaObjectHandler` 自动填充）。
- 每张表及每个字段均须通过 `COMMENT ON TABLE` 与 `COMMENT ON COLUMN` 补充中文注释。
