# CLAUDE.md

This file provides guidance to Claude Code when working with code in this repository.

## Project Overview

A Spring Boot 2.7.x blog backend (JDK 1.8) with MyBatis-Plus, H2 database, JWT authentication, and a Vue 3 frontend.

## Project Structure

```
├── src/main/java/          # Spring Boot 后端源码
│   └── com/example/blog/
│       ├── common/          # 公共层 (config, dto, exception, util)
│       ├── entity/          # 数据库实体
│       ├── mapper/          # MyBatis-Plus Mapper
│       ├── service/         # 业务逻辑
│       └── controller/      # REST API
├── src/main/resources/
│   ├── application.yml      # 配置文件
│   └── schema.sql           # 数据库 DDL
├── src/test/java/           # 测试代码
├── blog-frontend/           # Vue 3 前端项目
├── pom.xml                  # Maven 构建
└── .trellis/                # Trellis 工作流配置
```

## Key Commands

| Action | Command |
|--------|---------|
| 后端编译 | `mvn compile -f pom.xml` |
| 后端运行 | `mvn spring-boot:run -f pom.xml` |
| 运行测试 | `mvn test -f pom.xml` |
| 前端启动 | `cd blog-frontend && npm run dev` |
| 前端构建 | `cd blog-frontend && npm run build` |
| 全部测试 | `mvn test -f pom.xml` |

> Note: Use `cmd.exe /c "py ..."` for Python scripts (Trellis tooling).

## Default Credentials

- Admin: `admin` / `admin123`
- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`

## Trellis Compliance

When a Trellis task is active (status = `in_progress`), the AI MUST follow the workflow phases:

| Phase | Required Skill | When |
|-------|---------------|------|
| Planning | `trellis-brainstorm` | Before writing `prd.md`, explore requirements interactively |
| Pre-coding | `trellis-before-dev` | Before editing code, load project guidelines |
| Coding | `trellis-implement` (Agent) | Implement changes per planning artifacts |
| Review | `trellis-check` (Agent or Skill) | After code changes, verify quality |
| Wrap-up | `trellis-update-spec` | On completion, persist new knowledge to spec |

**Rules**:
- Do NOT skip to implementation without completing planning artifacts (`prd.md`, `design.md`, `implement.md` for complex tasks).
- Do NOT bypass skills with ad-hoc `AskUserQuestion` when a Trellis skill is specified for that phase.
- Always invoke skills via the `Skill` tool, not manually.
