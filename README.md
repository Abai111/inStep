# Photo Shop 项目 README

## 项目简介

Photo Shop 是一个基于 Java 的开源照片分享与交易系统，包含管理员后台和用户前端模块。项目采用 Spring Boot 框架，结合 MyBatis、Redis 和 MySQL，支持用户发布照片、评论、点赞、收藏、发布需求、下单交易等功能。

该项目分为三个主要模块：

- `photo-admin`: 管理员后台接口模块
- `photo-web`: 用户前端接口模块
- `photo-common`: 公共组件、实体类、工具类等共享模块

## 功能特性

- **用户系统**：注册、登录、短信验证码、自动登录、用户信息管理
- **内容发布**：发布照片、发布需求、上传图片、编辑和删除内容
- **互动功能**：评论、点赞、收藏、用户行为记录
- **交易系统**：需求下单、订单管理
- **后台管理**：配置管理、分类管理、公式参数管理
- **数据分页**：支持分页查询和条件筛选
- **Redis 缓存**：用于用户会话、验证码、Token 管理
- **工具类支持**：日期处理、JSON 转换、文件上传、MD5 加密等

## 技术栈

- Spring Boot
- MyBatis
- Redis
- MySQL
- Maven
- JDK 1.8+
- RESTful API 设计

## 模块说明

### photo-admin

管理员后台接口模块，提供系统配置、分类管理、参数配置等后台功能。

### photo-web

用户前端接口模块，提供用户注册登录、发布照片、评论、点赞、发布需求、交易等功能。

### photo-common

公共模块，包含实体类、工具类、异常处理、分页封装、Redis 工具、数据库 Mapper 接口等。

## 安装与部署

### 环境要求

- JDK 1.8+
- Maven 3.5+
- MySQL 5.7+
- Redis 3.0+

### 数据库配置

在 `application.yml` 中配置数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/photo_shop?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### Redis 配置

在 `application.yml` 中配置 Redis：

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    lettuce:
      pool:
        max-active: 8
        max-wait: 2000
        max-idle: 4
        min-idle: 1
        timeout: 3000
```

### 启动项目

分别启动 `photo-admin` 和 `photo-web` 模块：

```bash
# 启动 admin 模块
cd photo-admin
mvn spring-boot:run

# 启动 web 模块
cd photo-web
mvn spring-boot:run
```

## 使用说明

### 用户注册与登录

- `/account/register`：注册新用户
- `/account/login`：用户登录
- `/account/autoLogin`：自动登录（基于 Token）
- `/account/logout`：退出登录

### 内容发布

- `/postInfo/add`：发布照片
- `/wanted/add`：发布需求
- `/postInfo/updatePostInfoByPostId`：编辑照片内容
- `/wanted/updateWantedInfoByWantedId`：编辑需求内容

### 互动功能

- `/comment/postComment`：发表评论
- `/userAction/doAction`：点赞、收藏、举报等用户行为

### 后台管理

- `/baseConfig/loadDataList`：配置信息管理
- `/categoryInfo/loadDataList`：分类管理
- `/formulaParams/loadDataList`：公式参数管理

## 贡献指南

欢迎贡献代码和改进文档。请遵循以下步骤：

1. Fork 项目
2. 创建新分支 (`git checkout -b feature/new-feature`)
3. 提交更改 (`git commit -am 'Add some feature'`)
4. 推送分支 (`git push origin feature/new-feature`)
5. 创建 Pull Request

## 协议

本项目采用 MIT License，请查看 [LICENSE](LICENSE) 文件。