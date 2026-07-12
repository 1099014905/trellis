# 评论系统 — 实施计划

## 实施步骤（共 8 步）

---

### Step 1: 数据库 + 实体 + Mapper

修改 `schema.sql` 新增 comments 表，创建实体和 Mapper。

**文件**:
- `src/main/resources/schema.sql` — 追加 CREATE TABLE comments
- `src/main/java/com/example/blog/entity/Comment.java` — 实体
- `src/main/java/com/example/blog/mapper/CommentMapper.java` — Mapper

**验证**: `mvn compile` 编译通过。

---

### Step 2: DTO + 后台 Service

创建评论模块的后端核心代码。

**文件**:
- `src/main/java/com/example/blog/common/dto/CommentRequest.java`
- `src/main/java/com/example/blog/common/dto/CommentResponse.java`
- `src/main/java/com/example/blog/service/CommentService.java` — 接口
- `src/main/java/com/example/blog/service/impl/CommentServiceImpl.java` — 实现

**验证**: `mvn compile` 编译通过。

---

### Step 3: Controller（前台 API + 后台 API）

**文件**:
- `src/main/java/com/example/blog/controller/CommentController.java` — 前台 POST/GET 评论
- `src/main/java/com/example/blog/controller/AdminCommentController.java` — 后台审核/删除

**验证**: `mvn compile` 编译通过。

---

### Step 4: 后端测试

**文件**:
- `src/test/java/com/example/blog/service/CommentServiceImplTest.java` — Service 单元测试
- 修改 `BlogApplicationTests.java` 补充评论集成测试

**验证**: `mvn test` 全部通过（38 → 45+ 测试）。

---

### Step 5: 前端 API + 评论组件

**文件**:
- `blog-frontend/src/api/comments.js` — 评论 API 封装
- 修改 `blog-frontend/src/views/public/ArticleDetail.vue` — 底部添加评论表单和列表

**验证**: `npm run build` 构建通过。

---

### Step 6: 后台评论管理页

**文件**:
- `blog-frontend/src/views/admin/CommentManage.vue` — 评论管理页面
- 修改 `blog-frontend/src/router/index.js` — 添加路由
- 修改 `blog-frontend/src/components/AdminLayout.vue` — 侧栏加菜单项

**验证**: `npm run build` 构建通过。

---

### Step 7: 联调测试

完成后端 + 前端全链路验证：
1. 启动后端 → 前端
2. 前台文章页提交评论 → 提示待审核
3. 后台评论管理页看到 PENDING 评论 → 审核通过
4. 前台刷新 → 评论显示

**验证**: 全功能可用。

---

### Step 8: 收尾

- `trellis-check` 质量检查
- `trellis-update-spec` 记录经验
- 提交代码

---

## 验证方式

```bash
# 后端测试
mvn test -f pom.xml

# 前端构建
cd blog-frontend && npm run build

# 全链路手动测试
# 1. 启动后端
# 2. cd blog-frontend && npm run dev
# 3. 打开前台文章详情 → 提交评论
# 4. 打开后台评论管理 → 审核
```
