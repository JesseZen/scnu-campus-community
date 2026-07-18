# SCNU Campus Community

## Docker 一键启动

前提：本机已启动 Docker Desktop。

```bash
docker compose up --build -d
```

启动后访问：

- 前端：http://localhost:5173
- 后端健康检查：http://localhost:8080/api/health
- MySQL：localhost:3306，账号 `root`，密码 `root`，库名 `scnu_platform`
- Redis：localhost:6379

## 演示账号

- 学号：`2026004001`
- 密码：`123456`
- 用户名：`李凯`

教师验收账号：

- 工号：`2026004099`
- 密码：`Teacher123!`
- 用户名：`项目展示导师`

公共注册只会创建学生账号；教师账号由系统预置或由管理员在后台创建。

首次启动或升级到最新迁移后，系统会自动写入一批演示用帖子、评论和通知，适合直接做课堂展示。

停止服务：

```bash
docker compose down
```

停止并清空本地开发数据库/缓存卷：

```bash
docker compose down -v
```

查看日志：

```bash
docker compose logs -f backend
docker compose logs -f frontend
```

## 域名反向代理

仓库内提供了 `book.yttk.de` 的 nginx 配置模板：

- [deploy/nginx/book.yttk.de.conf](/Users/jesse/dev/scnu-campus-community/deploy/nginx/book.yttk.de.conf)

容器启动后，宿主机 nginx 只需要把域名流量反代到 `127.0.0.1:5173`，前端容器会继续把 `/api` 请求转发给后端容器。

如果服务器上已有程序占用了 `8080` 等常见端口，建议直接使用仓库内的服务端 compose 文件启动：

```bash
docker compose -f deploy/docker-compose.server.yml up --build -d
```

这份配置会把服务只绑定到宿主机本机地址，并将后端改为 `127.0.0.1:18080`，避免与现有服务冲突。
