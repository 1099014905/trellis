# 评论系统 — 技术设计

## 架构

```
读者浏览器                    Spring Boot                   H2
  │                            │                          │
  │ POST /api/articles/1/      │                          │
  │   comments                 │  INSERT INTO comments     │
  │  (昵称+内容)               │  (status=PENDING)         │
  ├───────────────────────────►│─────────────────────────►│
  │                            │                          │
  │ GET /api/articles/1/       │                          │
  │   comments?page=1          │  SELECT WHERE             │
  │                            │    status=APPROVED        │
  │◄───────────────────────────┤◄─────────────────────────┤
  │                            │                          │
管理员浏览器                                                  │
  │                            │                          │
  │ GET /api/admin/comments    │  SELECT ALL               │
  │ PUT /api/admin/comments/   │  UPDATE status=APPROVED   │
  │   1/approve                │                          │
```

## 后端设计

### 新增文件

```
src/main/java/com/example/blog/
├── entity/Comment.java              # 评论实体
├── mapper/CommentMapper.java        # MyBatis-Plus Mapper
├── service/CommentService.java      # 接口
├── service/impl/CommentServiceImpl.java  # 实现
├── controller/
│   ├── CommentController.java       # 前台评论 API
│   └── AdminCommentController.java  # 后台评论管理 API
└── common/dto/
    ├── CommentRequest.java          # 提交评论 DTO
    ├── CommentResponse.java         # 评论响应 DTO
    └── CommentPageRequest.java      # 评论分页查询参数
```

### 数据表

```sql
CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    article_id BIGINT NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    email VARCHAR(200),
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE
);
```

### API 详细

**POST /api/articles/{articleId}/comments**（公开）
- Request: `{ "nickname": "...", "email": "...", "content": "..." }`
- Response: `{ "code": 200, "message": "评论已提交，待审核" }`
- 校验：nickname 1-50 字符必填，content 1-1000 字符必填，email 格式可选

**GET /api/articles/{articleId}/comments**（公开）
- Query: `page, size`
- Response: `PageResult<CommentResponse>`（仅 APPROVED 状态）
- 按 `created_at DESC` 排序

**GET /api/admin/comments**（ADMIN）
- Query: `page, size, status, articleId`
- Response: `PageResult<CommentResponse>`（全部状态）

**PUT /api/admin/comments/{id}/approve**（ADMIN）
- Response: `{ "code": 200, "message": "审核通过" }`

**DELETE /api/admin/comments/{id}**（ADMIN）
- Response: `{ "code": 200, "message": "删除成功" }`

## 前端设计

### 新增/修改文件

```
blog-frontend/src/
├── api/comments.js                     # 新增 - 评论 API
├── views/public/ArticleDetail.vue      # 修改 - 底部加评论区域
└── views/admin/
    └── CommentManage.vue               # 新增 - 评论管理页
```

### 前台提交表单 (ArticleDetail.vue 底部)

```
┌─────────────────────────────────────┐
│  评论 (3)                            │
├─────────────────────────────────────┤
│  ┌──────────┐ ┌──────────────────┐  │
│  │ 昵称 *   │ │ 邮箱（可选）      │  │
│  └──────────┘ └──────────────────┘  │
│  ┌──────────────────────────────┐   │
│  │ 写下你的评论...              │   │
│  └──────────────────────────────┘   │
│           [提交评论]                │
├─────────────────────────────────────┤
│  👤 张三  2026-07-10               │
│  写得很棒，学习了！                │
├─────────────────────────────────────┤
│  👤 李四  2026-07-09               │
│  感谢分享！                        │
├─────────────────────────────────────┤
│          [1] [2] [3]              │
└─────────────────────────────────────┘
```

### 后台管理 (CommentManage.vue)

- el-table 展示：昵称、文章标题、内容摘要、状态、时间、操作
- el-tag 显示状态（PENDING=warning, APPROVED=success, REJECTED=info）
- 状态筛选器
- 操作：审核通过按钮、删除按钮（el-popconfirm）
- 点击文章标题可跳转到编辑

### Vue Router 新增

```js
{ path: '/admin/comments', name: 'CommentManage', component: () => import('...') }
```

AdminLayout 侧栏新增"Comments"菜单项。

## 安全考虑

- POST 评论接口做输入校验（昵称长度、内容长度、邮箱格式）
- 评论内容在渲染时做 HTML 转义（Vue 默认 {{ }} 已转义）
- 后台接口 ADMIN 权限保护
- 评论表不存储 IP 等隐私信息（MVP 简化）
