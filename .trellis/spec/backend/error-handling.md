# Error Handling

> How errors are handled in this project.

---

## Overview

The project uses a unified REST API error response pattern via `ApiResponse<T>` wrapper and `GlobalExceptionHandler`.

---

## Error Response Format

All API responses follow this structure:

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

Error responses:

```json
{
  "code": 404,
  "message": "文章不存在",
  "data": null
}
```

---

## Error Codes (ErrorCode enum)

| Code | Name | When |
|------|------|------|
| 200 | SUCCESS | Request succeeded |
| 400 | BAD_REQUEST | Validation failed or bad input |
| 401 | UNAUTHORIZED | Authentication required/failed |
| 403 | FORBIDDEN | Insufficient permissions |
| 404 | NOT_FOUND | Resource not found |
| 409 | CONFLICT | Duplicate name or resource conflict |
| 500 | INTERNAL_ERROR | Unexpected server error |

---

## Patterns

### BusinessException
Throw `BusinessException(ErrorCode, message)` from Service layer for expected errors:

```java
throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
throw new BusinessException(ErrorCode.CONFLICT, "分类名称已存在");
```

### Validation Errors
Use `@Valid` + `@NotBlank/@Size` on Request DTOs. Violations return 400 with field errors:

```json
{
  "code": 400,
  "message": "参数校验失败",
  "data": { "title": "文章标题不能为空" }
}
```

### Unauthorized Access
- No/invalid JWT → 401
- Insufficient role → 403

### Catch-all
Unexpected exceptions → 500 with generic "服务器内部错误" message. Full stack trace logged server-side.
