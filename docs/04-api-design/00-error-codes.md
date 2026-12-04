# 全局错误码与统一响应规范

## 统一响应结构

所有 HTTP 接口按 RESTful 语义返回对应 HTTP 状态码，响应体统一采用 `ApiResponse<T>` 结构（为 `null` 的字段自动省略）：

```json
{
  "code": "SUCCESS",
  "message": "响应成功",
  "data": {}
}
```

参数校验失败时返回结构化 `errors` 数组：

```json
{
  "code": "VALIDATION_ERROR",
  "message": "参数校验失败",
  "errors": [
    {
      "field": "originalName",
      "message": "原始文件名不能为空"
    }
  ]
}
```

分页数据统一封装在 `data` 的 `PageResult<T>` 中，包含 `items`、`total`、`page`、`size`、`totalPages` 五个字段；对外响应 VO 中的主键与账号 ID 字段统一输出为 `String`。

每次 HTTP 响应均在响应头中返回 `X-Request-Id` 用于前后端日志串联排查（客户端传入非空值时原样透传，缺失时自动生成 32 位随机 ID）。

路由前缀约定：用户端接口统一使用 `/api/v1/**`，管理端接口统一使用 `/api/v1/admin/**`。

---

## 全局错误码表

以下错误码定义于 `com.nep.shiori.common.api.ApiCode`：

| HTTP 状态码 | 错误码 | 默认提示文案 | 说明 |
| :--- | :--- | :--- | :--- |
| `200` | `SUCCESS` | 响应成功 | 请求处理成功 |
| `400` | `BAD_REQUEST` | 请求参数错误 | 缺参、参数类型不匹配、请求体格式错误等 |
| `400` | `VALIDATION_ERROR` | 参数校验失败 | Bean Validation / 约束校验失败 (附带 `errors`) |
| `401` | `UNAUTHORIZED` | 未登录或登录已过期 | 缺少有效认证上下文或令牌失效 |
| `403` | `FORBIDDEN` | 无权访问该资源 | 账号类型、角色或资源归属不满足要求 |
| `404` | `NOT_FOUND` | 请求的资源不存在 | 未知路由或目标业务资源不存在 |
| `405` | `METHOD_NOT_ALLOWED` | 请求方法不支持 | HTTP 方法不匹配 |
| `409` | `CONFLICT` | 资源状态冲突 | 唯一约束冲突、重复操作或业务状态冲突 |
| `413` | `CONTENT_TOO_LARGE` | 请求内容或上传文件过大 | 请求体或上传文件超过大小限制 |
| `429` | `TOO_MANY_REQUESTS` | 请求过于频繁，请稍后再试 | 触发频率限制 |
| `500` | `INTERNAL_ERROR` | 服务器内部错误 | 未预期服务端异常 (对外隐藏内部堆栈详情) |
