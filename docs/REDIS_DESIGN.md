# Redis 缓存与登录风控设计

## 1. 项目定位

本模块用于把 `vhr2.0` 从普通 CRUD 项目提升为可讲解的工程型项目：围绕“读多写少的字典数据缓存”和“登录暴力破解防护”两个真实问题，使用 Spring AOP、Redis、Lua 脚本与 Spring Security 过滤器链完成无侵入改造。

简历表述建议：

> 基于 Spring Boot + Redis + Spring AOP 实现字典缓存与登录风控；通过自定义注解统一缓存读写与失效，使用 Lua 保证验证码单次消费和失败计数原子性，并设计 Redis 故障降级策略。

## 2. 分层结构

| 层 | 路径 | 职责 |
|---|---|---|
| 配置 | `vhr-web/src/main/resources/application.yaml` | Redis 连接、TTL、登录阈值、可信代理 |
| 注解 | `vhr-framework/.../security/limit/LoginAttemptGuarded.java` | 登录风控切入点 |
| 注解 | `vhr-framework/.../service/cache/CachedDictionary.java`、`EvictDictionary.java`、`EvictAllDictionaries.java` | 字典缓存切入点 |
| 切面 | `LoginAttemptAspect.java`、`DictionaryCacheAspect.java` | 横切逻辑，不侵入业务代码 |
| 能力服务 | `LoginAttemptService.java`、`CaptchaService.java`、`DictionaryCacheService.java` | Redis 操作、Lua、降级 |
| 入口 | `JsonFilter.java`、`SecurityConfig.java`、各 Controller | 组装业务链路 |
| 脚本 | `scripts/redis-e2e.mjs`、`scripts/redis-benchmark.mjs` | 可复现验证与压测 |
| 文档 | `docs/REDIS_DESIGN.md`、`docs/diagrams/*.drawio` | 设计说明与图示 |

设计原则：切面只做编排，Redis 语义集中在 Service，Controller 只声明注解，Security 只负责认证入口与响应。

## 3. Redis Key 设计

| Key | 类型 | TTL | 用途 |
|---|---|---:|---|
| `vhr:dict:<name>` | String(JSON) | 600s | 字典缓存，值为完整 `RespBean` |
| `vhr:captcha:<captchaId>` | String | 300s | 图形验证码答案，一次性消费 |
| `vhr:captcha:rate:<ip>` | String(count) | 60s | 验证码接口按 IP 请求频率限制 |
| `vhr:login:fail:<ip>:<username>` | String(count) | 300s | 登录失败计数，窗口内累加 |
| `vhr:jwt:blacklist:<sha256>` | String | token 剩余有效期 | 登出后吊销 JWT |

登录失败计数采用 `IP + 用户名` 复合维度：

- 避免同一 NAT 出口下不同账号互相误锁；
- 避免攻击者用自己的账号成功登录来清空其他账号的失败计数；
- 用户名来自登录 JSON，由 `JsonFilter` 写入 request attribute，失败处理器复用。

## 4. 关键决策

### 4.1 不直接使用 Spring Cache

`@Cacheable` 无法自然表达本项目的 `RespBean` 信封、固定 key 集合失效、Redis 降级以及登录计数的 Lua 原子语义，因此使用自定义注解 + AOP。

### 4.2 为什么登录注解不放在 Filter 上

`JsonFilter` 运行在 Spring Security 过滤器链中，代理行为不稳定。实现中改为抽取 `LoginGuardService`，由普通 Spring Bean 承载 `@LoginAttemptGuarded`，Filter 只调用该服务，保证 AOP 稳定生效。

### 4.3 字典缓存为什么缓存完整 RespBean

Controller 注解方法返回 `RespBean`。缓存完整信封可以保持缓存命中与未命中时的响应结构一致，避免把 `RespBean` 再包一层导致前端 `data` 变成嵌套对象。

### 4.4 验证码为什么必须原子删除

`GETDEL` / Lua 保证“读取答案并删除”是原子操作，防止并发请求重复使用同一个验证码；验证码图片 6 位并增加旋转/噪点，生成接口按 IP 限流。登出时以 token 的 SHA-256 为 key 写入黑名单，TTL 为 token 剩余有效期。

### 4.5 Redis 故障降级

| 场景 | 策略 | 原因 |
|---|---|---|
| 字典缓存读失败 | 直接查库 | 缓存是加速项，不能影响主流程 |
| 字典缓存写失败 | 忽略，返回本次查询结果 | TTL 到期后自然恢复 |
| 登录计数读写失败 | fail-open，不锁定 | 避免 Redis 故障导致全站无法登录 |
| 验证码读写失败 | fail-closed，返回明确提示 | 不允许在验证码不可用时绕过认证 |
| JWT 黑名单读写失败 | fail-open，不拦截 | Redis 故障不应导致全站已登录用户被强制登出 |

### 4.6 并发封顶

Lua 脚本在 `INCR` 前先读取当前失败次数，达到 `max-attempts` 后直接返回，不再累加。这样即使多个失败请求同时通过 AOP 前置检查，Redis 中的计数也不会突破阈值。抗压测试曾复现 12 并发把计数写到 12 的问题，修复后连续两次压测计数稳定为 5。

### 4.7 Redis 三大缓存问题

| 问题 | 当前方案 | 验证结果 |
|---|---|---|
| 缓存穿透 | 字典 key 固定白名单；loader 返回 null 时写入 `__VHR_NULL__` 短 TTL 哨兵，直接短路回源 | 哨兵写入后接口返回空，未触发查库；白名单外 key 不进入缓存层 |
| 缓存击穿 | `SETNX` 互斥锁 + 双重检查 + Lua 校验后删锁；未抢到锁的请求短暂等待后读取缓存 | 200 并发冷启动全部成功，锁最终释放；极限冷路径 p95 从 525.4ms 降至 156.7ms |
| 缓存雪崩 | TTL 从固定 600s 改为 600~720s 随机抖动，降低批量同时过期概率 | 6 个字典 key TTL 实测为 607~720s，互不相等 |

配置位于 `application.yaml` 的 `vhr.dict-cache`：`ttl-seconds`、`ttl-jitter-seconds`、`null-ttl-seconds`、`lock-ttl-seconds`、`lock-wait-millis`、`lock-wait-attempts`。

## 5. 可信代理

默认不信任 `X-Forwarded-For`，直接使用 `request.getRemoteAddr()`，避免客户端伪造 IP。

部署在 Nginx 之后可显式开启：

```yaml
vhr:
  login-limit:
    trust-forwarded-for: true
    trusted-proxies: 127.0.0.1,10.0.0.0/8
```

只有请求来自可信代理时才解析 `X-Forwarded-For` 的第一段，否则仍使用远端地址。

## 6. 验证方式

```powershell
$env:VHR_TEST_USERNAME = 'admin'
$env:VHR_TEST_PASSWORD = 'your-initial-password'

# 端到端：登录、验证码、限流、字典缓存、锁定顺序
node scripts/redis-e2e.mjs

# 基准：字典接口冷/热路径耗时对比
node scripts/redis-benchmark.mjs
```

两段脚本均设置单次请求超时，避免测试卡住；外层命令建议统一使用 5 分钟超时。

需要避免影响正在使用的页面时，可用环境变量隔离目标端口与 Redis DB：

```bash
VHR_BASE_URL=http://127.0.0.1:8082 VHR_REDIS_DB=1 node scripts/redis-e2e.mjs
```

后端启动时需同步指定 `--server.port=8082 --spring.data.redis.database=1`。

## 7. 基准结果

两次运行，样本数均为 20；最终结果见 `docs/redis-benchmark-result.md`。

| 路径 | avg(ms) | p95(ms) |
|---|---:|---:|
| 冷路径（删 key，查库并回填） | 22.6 | 112.7 |
| 热路径（直接命中 Redis） | 14.9 | 22.2 |

结论：热路径平均耗时约为冷路径的 66%，p95 抖动显著下降；本地回环环境下差异受Tomcat与JSON序列化影响，数据用于证明缓存链路生效，不作为生产压测结论。

### 7.1 高强度压测

在端口 `8082`、Redis DB 1 隔离环境进行，避免影响正在使用的页面：

| 场景 | 冷路径 | 热路径 | 验证码 | 登录失败并发 | 结果 |
|---|---|---|---|---|---|
| 高强度第一轮 | 1000/100，p95 529.5ms | 1000/100，p95 148.8ms | 300/50 | 50/50，计数=5 | PASS |
| 高强度第二轮 | 2000/150，p95 614.7ms | 2000/150，p95 258.9ms | 500/80 | 100/100，计数=5 | PASS |
| 极高压测第一轮 | 5000/200，p95 542.4ms | 5000/200，p95 227.5ms | 1000/100 | 200/200，计数=5 | PASS |
| 极高压测第二轮 | 10000/250，p95 525.4ms | 10000/250，p95 213.7ms | 2000/120 | 300/300，计数=5 | PASS |
| 三大问题修复后常规 | 300/30，p95 316.8ms | 300/30，p95 89.8ms | 100/20 | 12/12，计数=5 | PASS |
| 三大问题修复后高强度 | 5000/200，p95 336.6ms | 5000/200，p95 253.0ms | 1000/100 | 200/200，计数=5 | PASS |
| 三大问题修复后极限 | 10000/250，p95 156.7ms | 10000/250，p95 133.0ms | 2000/120 | 300/300，计数=5 | PASS |

第二轮首次执行时，测试脚本在 100 并发登录中对每个请求同步调用 `redis-cli` 取验证码答案，客户端事件循环被阻塞，触发 5 秒请求超时；后端日志无 ERROR/Exception。改为预先并发生成验证码后重试，全部 PASS。这是测试方法问题，不是业务代码缺陷。

## 8. 已知取舍

- 限流窗口为固定窗口，不是滑动窗口；实现简单，边界处存在突发流量通过的可能。
- 字典 key 使用固定集合删除，不用 `KEYS`，依赖 key 常量集中维护。
- JWT secret 与数据库口令通过环境变量注入；生产环境应使用配置中心或密钥管理服务，并定期轮换。
