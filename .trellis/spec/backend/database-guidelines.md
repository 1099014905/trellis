# Database Guidelines

> ORM patterns, naming conventions, and schema design.

---

## ORM

We use **MyBatis-Plus 3.5.x** with `BaseMapper<T>` for CRUD and `LambdaQueryWrapper` for dynamic queries. No XML mappers for MVP — services handle cross-table assembly.

---

## Naming Conventions

| Element | Convention | Example |
|---------|-----------|---------|
| Table name | snake_case, plural | `articles`, `article_tags`, `comments` |
| Column name | snake_case | `created_at`, `category_id`, `article_id` |
| Primary key | `id BIGINT AUTO_INCREMENT` | — |
| Foreign key | `<referenced_table_singular>_id` | `article_id`, `category_id` |
| Timestamps | `created_at`, `updated_at` | `TIMESTAMP DEFAULT CURRENT_TIMESTAMP` |
| Status field | `VARCHAR(20)` with uppercase | `'DRAFT'`, `'PUBLISHED'`, `'PENDING'` |

---

## Entity Mapping

```java
@Data
@TableName("comments")  // maps to DB table
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long articleId;        // camelCase → snake_case auto-mapped
    private String nickname;
    private String content;
    private String status;
    private LocalDateTime createdAt;
}
```

MyBatis-Plus `map-underscore-to-camel-case: true` handles field mapping automatically.

---

## Schema Patterns

### Standard entity table
```sql
CREATE TABLE IF NOT EXISTS entities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Content/comment table (with TEXT/CLOB)
```sql
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    article_id BIGINT NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE
);
```

### Many-to-many join table
```sql
CREATE TABLE article_tags (
    article_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (article_id, tag_id),
    FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);
```

---

## CASCADE Rules

- `ON DELETE CASCADE` — join tables and owned children (comments, article_tags)
- `ON DELETE SET NULL` — optional references (category_id on articles)

---

## Query Patterns

Use `LambdaQueryWrapper` for dynamic conditions:

```java
LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(Comment::getArticleId, articleId)
       .eq(Comment::getStatus, "APPROVED")
       .orderByDesc(Comment::getCreatedAt);
commentMapper.selectPage(new Page<>(page, size), wrapper);
```

Use `selectCount(wrapper)` for existence checks before delete.
