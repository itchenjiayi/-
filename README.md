# vhr2.0

Spring Boot 3 + Vue 3 实现的仓库/人事管理系统，包含员工档案、薪资、奖惩、统计、权限、操作日志、JWT 认证、Redis 缓存与登录风控。

## 技术栈

- 后端：Java 17、Spring Boot 3.2.1、Spring Security、MyBatis-Plus、MySQL、Redis
- 前端：Vue 3、Vite、Element Plus、Pinia
- 工程化：Maven 多模块、自定义 AOP 注解、Lua 原子脚本、可复现验证脚本

## 模块

| 模块 | 职责 |
|---|---|
| `vhr-framework` | 统一响应、异常、JWT、验证码、登录风控、缓存、系统数据维护 |
| `vhr-system` | 部门、职位、职称、奖惩、培训、调动、调薪、统计 |
| `vhr-employee` | 员工档案与字典数据 |
| `vhr-salary` | 工资账套与员工薪资配置 |
| `vhr-web` | Controller 聚合入口与启动配置 |

## 快速启动

### 1. 准备数据库与 Redis

- MySQL 8+，创建数据库 `vhr2024`（可使用其他名称，通过环境变量覆盖）
- 导入脱敏初始化脚本：`vhr/vhr2024_2024-01-09.sql`
- Redis 6+，默认连接 `127.0.0.1:6379`

初始化脚本中的操作员初始口令为 `123456`，口令以 BCrypt 存储。首次登录后请立即修改。

### 2. 配置环境变量

运行后端前必须设置：

| 变量 | 示例 | 说明 |
|---|---|---|
| `VHR_DB_PASSWORD` | `your-db-password` | MySQL 口令，无默认值 |
| `VHR_JWT_SECRET` | `random-string-at-least-32-chars` | JWT 签名密钥，无默认值，至少 32 字节 |

可选变量：

| 变量 | 默认值 |
|---|---|
| `VHR_DB_HOST` | `localhost` |
| `VHR_DB_PORT` | `3306` |
| `VHR_DB_NAME` | `vhr2024` |
| `VHR_DB_USERNAME` | `root` |
| `VHR_REDIS_HOST` | `127.0.0.1` |
| `VHR_REDIS_PORT` | `6379` |
| `VHR_REDIS_DB` | `0` |
| `VHR_SERVER_PORT` | `8081` |
| `VHR_CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` |
| `VHR_JWT_EXPIRATION` | `86400000` |
| `VHR_LOGIN_MAX_ATTEMPTS` | `5` |
| `VHR_LOGIN_WINDOW_SECONDS` | `300` |
| `VHR_TRUST_FORWARDED_FOR` | `false` |
| `VHR_CAPTCHA_RATE_LIMIT` | `60` |
| `VHR_BACKUP_DIR` | `./backup` |
| `VHR_INIT_SCRIPT` | `./vhr/vhr2024_2024-01-09.sql` |

`vhr/vhr-web/src/main/resources/application-example.yaml` 是配置参考；`application.yaml` 只保留环境变量占位符。

### 3. 启动

```powershell
$env:VHR_DB_PASSWORD = 'your-db-password'
$env:VHR_JWT_SECRET = 'a-long-random-secret'

cd vhr
mvn -q -DskipTests spring-boot:run -pl vhr-web

cd ..\vhr-vue
npm install
npm run dev
```

前端开发服务器默认 `http://localhost:5173`，通过 Vite 代理把 `/api` 请求转发到后端 `8081`。生产部署时可由 Nginx 同域反代 `/api`，或配置 `VHR_CORS_ALLOWED_ORIGINS`。

## 验证

```powershell
$env:VHR_TEST_USERNAME = 'admin'
$env:VHR_TEST_PASSWORD = '123456'

node scripts/redis-e2e.mjs
node scripts/redis-benchmark.mjs
```

脚本会写入 Redis 测试 key，并在结束时清理登录计数与字典 key。基准结果见 `docs/redis-benchmark-result.md`。

## 安全设计

- 密码使用 BCrypt，不返回前端；登录页不预填账号口令
- JWT 载荷不含角色与敏感信息；登出后通过 Redis 黑名单吊销 token
- 动态权限默认拒绝：未在菜单表登记的接口不自动放行
- 登录失败按 `IP + 用户名` 计数，Lua 脚本保证并发封顶
- 验证码一次消费，增加字符旋转/噪点，并按 IP 限制请求频率
- 登录 JSON 请求体限制 8 KB
- 数据库备份通过 `MYSQL_PWD` 传递口令，避免出现在命令行参数
- 认证与缓存均设计 Redis 故障降级；验证码服务不可用时拒绝放行

详细设计见 `docs/REDIS_DESIGN.md`，图示见 `docs/diagrams/`。

## 构建

```powershell
cd vhr
mvn -q -DskipTests clean package

cd ..\vhr-vue
npm run build
```

提交到 GitHub 前请确认环境变量、SQL 文件和本地备份目录中没有真实口令或个人数据。
