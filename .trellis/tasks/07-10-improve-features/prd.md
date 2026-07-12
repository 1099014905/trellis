# 完善博客系统功能 — 评论系统

## Goal

为博客系统增加评论功能，支持读者匿名发表评论，管理员后台审核管理。

## Background

博客系统已有完整的文章 CRUD、分类/标签管理和前后台界面。本次新增评论模块，完成最初规划的四个核心功能中的最后一个。

## Requirements

### 评论发表（前台）
- 匿名发表，无需注册
- 表单字段：昵称（必填）、邮箱（可选）、评论内容（必填）
- 评论内容为纯文本，不支持 Markdown，前端做 HTML 转义
- 提交后状态为"待审核"，提示用户"评论已提交，待审核通过后展示"
- 同一篇文章下多次评论不做频率限制（MVP）

### 评论列表（前台）
- 展示已审核通过的评论
- 按时间倒序排列
- 支持分页（每页 20 条）
- 显示：昵称、评论时间、评论内容
- 评论数在文章详情页顶部展示

### 评论审核（后台）
- 管理员可见全部评论列表（含待审核、已通过、已拒绝）
- 筛选：按文章、按状态
- 操作：审核通过、删除
- 评论管理入口在后台侧栏

## API 设计

| Method | URL | 权限 | 说明 |
|--------|-----|------|------|
| GET | `/api/articles/{articleId}/comments` | 公开 | 获取已审核评论（分页） |
| POST | `/api/articles/{articleId}/comments` | 公开 | 提交评论 |
| GET | `/api/admin/comments` | ADMIN | 后台评论列表（含全部状态） |
| PUT | `/api/admin/comments/{id}/approve` | ADMIN | 审核通过 |
| DELETE | `/api/admin/comments/{id}` | ADMIN | 删除评论 |

## Database

```sql
CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    article_id BIGINT NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    email VARCHAR(200),
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING / APPROVED / REJECTED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE
);
```

## Acceptance Criteria

- [ ] 读者在前台文章页可提交评论（填写昵称 + 内容）
- [ ] 提交后提示"评论已提交，待审核"
- [ ] 前台文章页展示已审核通过的评论列表（分页）
- [ ] 评论数在文章详情页顶部显示
- [ ] 后台侧栏增加"评论管理"入口
- [ ] 管理员在后台可按状态筛选评论
- [ ] 管理员可审核通过 / 删除评论
- [ ] 未审核的评论在前台不可见
- [ ] 无权限用户不能访问后台评论 API
- [ ] 后端 `mvn test` 全部通过（含新增测试）

## Out of Scope

- 用户注册/登录
- 评论回复/嵌套
- 邮件通知
- 验证码
- 评论内容 Markdown 渲染
