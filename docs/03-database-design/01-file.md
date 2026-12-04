# 文件服务数据库设计

本文档归档 `shiori-file` 模块在 `shiori` 库下已落地的表结构与索引定义。

---

## file_objects 表

存储所有通过 `shiori-file` 管理的通用对象存储文件元数据，以及预签名上传与延迟物理清理生命周期状态。

**字段**

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PK, GENERATED ALWAYS AS IDENTITY` | 主键 ID (数据库自增) |
| `category` | `VARCHAR(32)` | `NOT NULL` | 文件大类：`IMAGE`=图片 |
| `visibility` | `VARCHAR(32)` | `NOT NULL` | 访问可见性：`PUBLIC`=公开只读，`PRIVATE`=私有受控 |
| `bucket` | `VARCHAR(128)` | `NOT NULL` | 对象存储桶名称 (如 `shiori-public` / `shiori-private`) |
| `object_key` | `VARCHAR(512)` | `NOT NULL` | 桶内对象相对路径 (不含协议与域名，格式 `<prefix>/yyyy/MM/<uuid>.<ext>`) |
| `original_name` | `VARCHAR(512)` | `NOT NULL` | 上传时的原始文件名 (业务校验上限 255，库层放宽至 512 兜底) |
| `content_type` | `VARCHAR(128)` | `NOT NULL` | 文件 MIME 类型 (确认后以魔数检测结果落定) |
| `file_size` | `BIGINT` | `NOT NULL` | 文件大小 (字节，确认后以对象存储真实长度落定) |
| `etag` | `VARCHAR(128)` | — | 对象存储 ETag (去除双引号，上传确认前为空) |
| `status` | `VARCHAR(32)` | `NOT NULL` | 文件生命周期状态：`UPLOADING`=上传中，`AVAILABLE`=可用，`FAILED`=内容校验失败，`EXPIRED`=上传超时过期，`DELETED`=已逻辑删除 |
| `uploader_id` | `BIGINT` | `NOT NULL` | 上传者账号 ID |
| `uploader_type` | `VARCHAR(32)` | `NOT NULL` | 上传者账号类型：`USER`=普通用户，`ADMIN`=管理员 |
| `expires_at` | `TIMESTAMPTZ` | — | 预签名上传过期时间 (UTC) |
| `deleted_at` | `TIMESTAMPTZ` | — | 逻辑删除时间 (UTC) |
| `purged_at` | `TIMESTAMPTZ` | — | 底层对象存储物理清理完成时间 (UTC，未清理前为空) |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 (UTC) |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 更新时间 (UTC) |

**索引**

| 索引名 | 类型 | 字段 | 理由 |
| :--- | :--- | :--- | :--- |
| `uk_file_objects_bucket_key` | 唯一约束 | `(bucket, object_key)` | 保证同存储桶内对象路径全局唯一，防止对象覆盖冲突 |
| `idx_file_objects_admin_query` | 普通索引 | `(status, category, visibility, created_at DESC)` | 支撑管理端分页检索按状态、大类、可见性筛选并按创建时间倒序展示 |
| `idx_file_objects_uploader_created` | 普通索引 | `(uploader_id, uploader_type, created_at DESC)` | 支撑按上传者检索文件列表与归属排查 |
| `idx_file_objects_uploading_expires` | 部分索引 | `(expires_at) WHERE status = 'UPLOADING'` | 专供定时清理任务快速扫描超过 `expires_at` 仍未确认的上传记录 |
| `idx_file_objects_deleted_unpurged` | 部分索引 | `(deleted_at) WHERE status = 'DELETED' AND purged_at IS NULL` | 专供定时物理清理任务扫描超过删除宽限期且未回收的已删对象 |

**关系**

| 关系 | 目标表 | 逻辑关联字段 | 说明 |
| :--- | :--- | :--- | :--- |
| 逻辑关联 (无外键) | 用户/管理员账号表 | `uploader_id`, `uploader_type` | 标识文件上传者归属 |
| 被逻辑引用 (无外键) | 下游业务表 (如头像、小说封面) | 业务表存 `file_id` + 冗余 `object_key` | 写时进程内调用 `FileAssetService.requireAvailableFile` 校验，读时经 `resolvePublicUrl` 零查询拼装地址 |

**建表 SQL**

```sql
CREATE TABLE file_objects (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category VARCHAR(32) NOT NULL,
    visibility VARCHAR(32) NOT NULL,
    bucket VARCHAR(128) NOT NULL,
    object_key VARCHAR(512) NOT NULL,
    original_name VARCHAR(512) NOT NULL,
    content_type VARCHAR(128) NOT NULL,
    file_size BIGINT NOT NULL,
    etag VARCHAR(128),
    status VARCHAR(32) NOT NULL,
    uploader_id BIGINT NOT NULL,
    uploader_type VARCHAR(32) NOT NULL,
    expires_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    purged_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_file_objects_bucket_key UNIQUE (bucket, object_key)
);

CREATE INDEX idx_file_objects_admin_query ON file_objects (status, category, visibility, created_at DESC);
CREATE INDEX idx_file_objects_uploader_created ON file_objects (uploader_id, uploader_type, created_at DESC);
CREATE INDEX idx_file_objects_uploading_expires ON file_objects (expires_at)
WHERE status = 'UPLOADING';
CREATE INDEX idx_file_objects_deleted_unpurged ON file_objects (deleted_at)
WHERE status = 'DELETED'
    AND purged_at IS NULL;

COMMENT ON TABLE file_objects IS '通用文件资产表';
COMMENT ON COLUMN file_objects.id IS '主键 ID (数据库自增)';
COMMENT ON COLUMN file_objects.category IS '文件大类';
COMMENT ON COLUMN file_objects.visibility IS '访问可见性';
COMMENT ON COLUMN file_objects.bucket IS '对象存储桶名称';
COMMENT ON COLUMN file_objects.object_key IS '桶内对象相对路径';
COMMENT ON COLUMN file_objects.original_name IS '上传时的原始文件名';
COMMENT ON COLUMN file_objects.content_type IS '文件 MIME 类型';
COMMENT ON COLUMN file_objects.file_size IS '文件大小 (字节)';
COMMENT ON COLUMN file_objects.etag IS '对象存储 ETag';
COMMENT ON COLUMN file_objects.status IS '文件生命周期状态';
COMMENT ON COLUMN file_objects.uploader_id IS '上传者账号 ID';
COMMENT ON COLUMN file_objects.uploader_type IS '上传者账号类型';
COMMENT ON COLUMN file_objects.expires_at IS '预签名上传过期时间 (UTC)';
COMMENT ON COLUMN file_objects.deleted_at IS '逻辑删除时间 (UTC)';
COMMENT ON COLUMN file_objects.purged_at IS '底层对象物理清理时间 (UTC)';
COMMENT ON COLUMN file_objects.created_at IS '创建时间 (UTC)';
COMMENT ON COLUMN file_objects.updated_at IS '更新时间 (UTC)';
```
