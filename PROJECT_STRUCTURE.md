# 巴塞罗那球迷论坛系统项目结构说明

本项目采用前后端分离结构。

- 后端技术栈：Spring Boot + Spring MVC + MyBatis + MySQL
- 前端技术栈：Vue 3 + Vue Router + Axios + Element Plus
- 当前阶段只创建目录结构，不包含业务代码。

## 后端目录结构

```text
backend
└─ src
   └─ main
      ├─ java
      │  └─ com
      │     └─ barca
      │        ├─ controller
      │        ├─ service
      │        ├─ serviceImpl
      │        ├─ mapper
      │        ├─ entity
      │        ├─ dto
      │        ├─ config
      │        └─ utils
      └─ resources
         ├─ mapper
         └─ sql
```

## 后端目录作用说明

| 目录 | 作用说明 |
|---|---|
| `backend/src/main/java/com/barca/controller` | 控制层目录，用于编写用户、帖子、评论、分类、公告和后台管理相关接口。 |
| `backend/src/main/java/com/barca/service` | 业务接口层目录，用于定义系统业务方法，例如用户注册登录、帖子查询发布、评论管理等。 |
| `backend/src/main/java/com/barca/serviceImpl` | 业务实现层目录，用于实现 `service` 中定义的业务逻辑。 |
| `backend/src/main/java/com/barca/mapper` | MyBatis 数据访问接口目录，用于定义数据库增删改查方法。 |
| `backend/src/main/java/com/barca/entity` | 实体类目录，对应数据库表，例如 `user`、`post`、`comment`、`category`、`notice`。 |
| `backend/src/main/java/com/barca/dto` | 数据传输对象目录，用于封装前后端请求参数或接口返回数据。 |
| `backend/src/main/java/com/barca/config` | 配置类目录，用于放置跨域配置、MyBatis 配置等项目配置。 |
| `backend/src/main/java/com/barca/utils` | 工具类目录，用于放置通用工具方法，例如时间处理、返回结果封装辅助方法等。 |
| `backend/src/main/resources/mapper` | MyBatis XML 映射文件目录，用于编写 SQL 映射语句。 |
| `backend/src/main/resources/sql` | 数据库脚本目录，用于放置统一初始化脚本 `schema.sql`。 |

## 前端目录结构

```text
frontend
└─ src
   ├─ views
   ├─ router
   ├─ api
   ├─ components
   ├─ utils
   └─ assets
      ├─ css
      └─ images
```

## 前端目录作用说明

| 目录 | 作用说明 |
|---|---|
| `frontend/src/views` | 页面视图目录，用于放置首页、登录注册页、帖子列表页、帖子详情页、发帖页、个人中心和后台管理页。 |
| `frontend/src/router` | 路由配置目录，用于配置 Vue Router 页面跳转规则和简单前端权限判断。 |
| `frontend/src/api` | 接口封装目录，用于封装 Axios 请求，例如用户接口、帖子接口、评论接口、公告接口和后台管理接口。 |
| `frontend/src/components` | 公共组件目录，用于放置页面头部、底部、帖子卡片、分页组件等可复用组件。 |
| `frontend/src/utils` | 前端工具目录，用于封装 sessionStorage 用户信息读取、格式化时间等通用方法。 |
| `frontend/src/assets` | 静态资源目录，用于存放样式文件、图片等资源。 |
| `frontend/src/assets/css` | 样式目录，用于放置全局样式和页面公共样式。 |
| `frontend/src/assets/images` | 图片目录，用于放置项目中使用的静态图片资源。 |
