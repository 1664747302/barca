# 巴塞罗那球迷论坛系统

本项目为前后端分离课程设计项目。

- 后端：Spring Boot + Spring MVC + MyBatis + MySQL
- 前端：Vue 3 + Vue Router + Axios + Element Plus + Vite
- 默认后端端口：`8081`
- 默认前端端口：`5173`
- 统一接口前缀：`/api`

## 重启电脑后的启动顺序

1. 启动 MySQL 服务。
2. 确认数据库已初始化。
3. 确认后端数据库账号密码配置正确。
4. 在 IDEA 右上角选择 `Frontend Node Vite`，点击绿色三角形运行。
5. 浏览器打开 `http://127.0.0.1:5173`。

`frontend/package.json` 的 `npm run dev` 已经改成集成启动：它会先检查并启动 Spring Boot 后端，等待 `http://127.0.0.1:8081/api/health` 和数据库状态正常后，再启动 Vite 前端。因此在 IDEA 中点击前端运行配置即可，不需要先手动开后端。

## 1. 初始化数据库

首次运行或数据库丢失时，在 MySQL 中执行：

```sql
source E:/BAIYUN U Study/web全栈/barca/db/init.sql;
```

也可以在 Navicat、DataGrip、MySQL Workbench 中打开并执行：

```text
db/init.sql
```

该脚本会创建 `barca_forum` 数据库，并初始化用户、分类、帖子、评论、公告、球员、比赛等表和基础测试数据。

默认管理员账号：

```text
username: admin
password: 123456
```

## 2. 配置数据库账号密码

后端主配置文件 `backend/src/main/resources/application.yml` 已改为环境变量形式：

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/barca_forum?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:}
```

推荐做法：复制示例配置，不提交真实密码。

```powershell
Copy-Item backend/src/main/resources/application-local.yml.example backend/src/main/resources/application-local.yml
```

然后编辑：

```text
backend/src/main/resources/application-local.yml
```

把 `password: your_mysql_password` 改成你的 MySQL 密码。

也可以使用环境变量：

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的数据库密码"
```

## 3. 启动后端

单独启动后端：

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

验证健康检查：

```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/health
```

浏览器也可以访问：

```text
http://127.0.0.1:8081/api/health
```

正常返回中应包含：

```json
{
  "code": 200,
  "data": {
    "status": "UP",
    "database": "UP"
  }
}
```

如果 `database` 是 `DOWN`，说明后端已启动，但 MySQL、数据库名、账号或密码配置有问题。

## 4. 启动前端

单独启动前端：

```powershell
cd frontend
npm install
npm run dev
```

前端开发环境配置在：

```text
frontend/.env.development
```

默认内容：

```env
VITE_API_BASE_URL=/api
VITE_BACKEND_URL=http://127.0.0.1:8081
VITE_DEV_SERVER_PORT=5173
```

Vite 会把前端请求 `/api/**` 自动代理到 `http://127.0.0.1:8081`。

## 5. 一键启动和关闭

推荐在 IDEA 中运行 `Frontend Node Vite`。下面脚本只作为命令行备用方案。

一键启动：

```powershell
.\start-dev.bat
```

脚本会先启动后端，等待 `http://127.0.0.1:8081/api/health` 成功，再启动前端。

关闭服务：

```powershell
.\stop-dev.bat
```

或者手动关闭后端、前端两个命令行窗口。

## 6. 常见问题检查

- MySQL 未启动：先启动 MySQL 服务。
- 数据库不存在：执行 `db/init.sql`。
- 表不存在或首页无数据：重新执行 `db/init.sql`。
- 数据库密码错误：修改 `application-local.yml` 或设置 `DB_PASSWORD`。
- 后端端口被占用：关闭占用 `8081` 的进程，或设置 `SERVER_PORT` 并同步修改 `frontend/.env.development` 的 `VITE_BACKEND_URL`。
- 前端端口被占用：关闭占用 `5173` 的进程，或修改 `VITE_DEV_SERVER_PORT`。
- 接口路径错误：前端统一从 `frontend/src/api/request.js` 发起请求，默认 `VITE_API_BASE_URL=/api`；后端接口统一使用 `/api` 前缀。

## 7. 运行测试

后端测试：

```powershell
cd backend
.\mvnw.cmd test
```

前端构建验证：

```powershell
cd frontend
npm run build
```
