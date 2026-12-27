# 颐护到家 · 医疗家政一体化服务平台

> 把专业照护，请到家。

颐护到家是一个以「医疗护理 + 家政服务」为主体的全栈项目。它把原 `JavaProject01` 的微服务商城能力与 `source` 中的外卖业务能力，按居家康护场景重新整合：把「菜品 / 套餐 / 购物车 / 订单 / 派单 / 员工 / 评价」统一为 **康护服务 / 康护套餐 / 健康商城 / 预约清单 / 照护订单 / 派单履约 / 服务者工作台 / 真实评价**。

原有两个项目目录保持不动，新项目位于 `D:\Project\yihu-homecare`。

![首页预览](docs/screenshots/home.png)

## 亮点

- **医疗家政融合**：6 大服务分类（医疗护理、康复理疗、母婴护理、养老照护、家政服务、家电清洗），14 项上门服务、4 个康护套餐、13 件居家康护好物。
- **完整业务闭环**：客户预约 → 模拟支付 → 管理员派单 → 服务者接单 / 开始服务 / 填写服务记录并完成 → 客户查看记录并评价；支持取消、退款申请、驳回与审核通过。
- **三种角色工作台**：客户使用用户端与个人中心；管理员使用独立管理后台；服务者使用移动友好的服务者工作台。
- **真实微服务拆分**：Spring Cloud Gateway 统一入口与鉴权，Auth / Catalog / Trade / Care 四个独立业务服务，通过 OpenFeign 完成库存预占、派单和履约状态同步。
- **Redis 增强，可自动降级**：接入 Redis 5 实现登录 IP 限流、登录失败锁定、退出 / 停用后的令牌失效、下单幂等防重、未支付订单超时取消与目录读缓存。启动脚本自动探测 Redis；没有 Redis 时自动切换为无 Redis 降级模式，业务主流程仍完整可用。
- **零外部数据库依赖**：每个服务使用独立的 H2 文件数据库 + Flyway 版本化建表与初始化数据，无需先安装 MySQL 或 Nacos。
- **有辨识度的医疗家政视觉**：暖米色 + 深松绿 + 珊瑚橙，衬线标题、定制主题插画、克制的动效、适配 390px 手机至 1440px 桌面端。
- **可验证**：后端 105 项全链路 API 冒烟、72 项 Redis 增强断言、12 项超时自动取消（Redis 快速通道）断言、Redis 关闭模式 105 + 9 项回归、21 项浏览器端到端检查均通过。

## 界面预览

| 用户端首页 | 管理后台经营总览 |
| --- | --- |
| ![用户端首页](docs/screenshots/home.png) | ![管理后台](docs/screenshots/admin-dashboard.png) |

| 服务者工作台 | 服务详情页 |
| --- | --- |
| ![服务者工作台](docs/screenshots/staff-workspace.png) | ![服务详情](docs/screenshots/service-detail.png) |

## 功能清单

### 客户（用户端）

- 首页聚合：服务分类、热门服务、康护套餐、健康商城好物、康护团队、服务流程与真实评价。
- 康护服务：分类筛选、关键词搜索、综合 / 评分 / 价格排序、服务详情、服务内容、适合人群、流程、真实评价与同类推荐。
- 康护套餐：套餐列表与详情，展示包含项目、项目价值、有效期、购买数量与合计。
- 健康商城：商品分类、搜索、排序、商品详情、库存状态、收藏、加入购物车、立即购买。
- 预约清单：服务 / 套餐 / 商品混合结算，勾选项目、修改数量、移除、清空。
- 确认订单：选择 / 新增地址、预约日期与上门时段、选择家庭成员健康档案、服务备注、模拟支付方式。
- 我的订单：状态筛选；订单详情展示项目、预约 / 上门信息、健康档案快照、服务者与履约记录、费用明细、完整时间线。
- 订单操作：支付、取消待支付订单、申请退款、确认服务完成、发表 5 星评价、查看服务记录。
- 个人中心：个人资料与修改密码、服务地址管理、家庭健康档案管理、我的收藏。
- 登录 / 注册：JWT 登录态、演示账号快捷填充、角色登录后跳转。

### 平台管理员（管理后台）

- 经营总览：累计实收、今日实收、订单与今日新增、服务安排、注册客户、待办提醒、近 14 天实收柱状图、订单状态环形图、服务者履约排行、库存提醒、最新订单。
- 订单管理：关键词 / 状态筛选、分页、订单详情、派单、改派、查看服务记录与时间线、退款通过 / 驳回。
- 服务管理：筛选 / 分页、新增、编辑、上下架、首页推荐、评分 / 价格 / 封面主题等配置。
- 商品管理：筛选 / 分页、新增、编辑、上下架、库存维护、首页推荐。
- 服务者管理：筛选、新增服务者（同步创建服务者登录账号）、编辑资料、暂停 / 恢复接单（同步停用 / 启用登录账号）。
- 用户管理：按关键词 / 角色 / 状态筛选、分页、启用 / 停用客户账号。
- 评价管理：筛选 / 分页、回复 / 修改回复、隐藏 / 恢复显示评价。

### 康护服务者（服务者工作台）

- 工作台首页：今日待服务、待确认接单、服务进行中、累计已完成统计。
- 派单列表：待处理 / 服务中 / 已完成 / 全部派单标签切换，展示日期、时段、服务对象、地址、联系人、健康档案摘要与客户备注。
- 接单与履约：确认接单、开始服务、填写服务记录并完成服务（服务小结、生命体征、健康观察、照护建议、实际服务时长）。
- 派单详情：查看完整健康档案、服务安排与历史服务记录。

## 技术架构

```mermaid
flowchart LR
    U[浏览器<br/>客户 / 管理员 / 服务者] --> FE[Vue 3 + TypeScript + Pinia + Element Plus<br/>Vite 开发 / 预览]
    FE -->|/api 代理| GW[hai-gateway :9000<br/>登录限流 · JWT 鉴权 · 令牌撤销 · 角色隔离 · 路由]
    GW --> A[hai-auth :9001<br/>用户 / 地址 / 家庭健康档案 / 收藏]
    GW --> C[hai-catalog :9002<br/>服务 / 商品 / 套餐 / 库存预占]
    GW --> T[hai-trade :9003<br/>购物车 / 订单 / 支付 / 退款 / 评价 / 看板]
    GW --> R[hai-care :9004<br/>服务者 / 派单 / 服务记录]
    T -->|OpenFeign| A
    T -->|OpenFeign| C
    T -->|OpenFeign| R
    R -->|OpenFeign| A
    R -->|OpenFeign| T
    GW -. 限流 / 令牌撤销 .-> RD[(Redis 5 :6379)]
    A -. 登录失败锁定 / 撤销名单 .-> RD
    C -. 目录读缓存 .-> RD
    T -. 幂等占位 / 未支付到期 ZSET .-> RD
    A --- DB1[(hai-auth H2 + Flyway)]
    C --- DB2[(hai-catalog H2 + Flyway)]
    T --- DB3[(hai-trade H2 + Flyway)]
    R --- DB4[(hai-care H2 + Flyway)]
```

- **后端**：Java 17（在 JDK 21 上构建验证）、Spring Boot 3.3.5、Spring Cloud 2023.0.3、Spring Cloud Gateway、OpenFeign、MyBatis-Plus 3.5.7、H2 2.2、Flyway、JJWT 0.12.6、Spring Security Crypto（BCrypt）、Spring Data Redis、Spring Cache、Redis 5.0。
- **前端**：Vue 3.5、TypeScript、Vite 5、Pinia、Vue Router 4、Element Plus、Axios、lucide-vue-next。
- **测试与验证**：Node.js `fetch` 全链路冒烟脚本、Playwright（Chromium）浏览器端到端验证。

更完整的拆分理由、数据模型、跨服务时序、集成映射和安全说明见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

## 快速开始

### 环境要求

- Windows 10 / 11（脚本为 PowerShell，兼容 Windows PowerShell 5.1 与 PowerShell 7）
- JDK 17 及以上（本机使用 JDK 21 构建、运行验证）
- Maven 3.8+、Node.js 18+（本机 Node.js 26）、npm
- 不需要 MySQL、Nacos；Redis 为可选增强（本机已有 Redis 5 时脚本会自动连接并启用，没有则自动切换为降级模式）

### 一键启动（当前机器已启动）

```powershell
cd D:\Project\yihu-homecare
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1
```

启动入口：**http://127.0.0.1:4178**

首次运行或删除 `target` / `dist` 后，脚本会自动执行 Maven 与前端构建；若 `frontend/node_modules` 不存在会自动 `npm install`。需要强制重建时加 `-Rebuild`：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1 -Rebuild
```

开发热更新模式（Vite Dev Server，端口 5178）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1 -Dev
```

停止：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\stop.ps1
```

清空演示数据库并回到初始数据（订单、评价、服务者、库存等全部恢复为种子数据；若 Redis 启用，同时清理 `yihu:*` 项目键）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1 -ResetData
```

强制关闭 Redis 增强（用于验证降级或本机没有 Redis）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1 -NoRedis
```

`-NoRedis` 时：登录限流、登录失败锁定、退出 / 停用令牌撤销、目录缓存、Redis 幂等占位与 ZSET 快速通道都关闭；原有 JWT 鉴权、订单 / 库存事务、评价与业务功能正常工作，未支付自动取消改为每次定时任务直接扫描数据库。`start.ps1` 在 Redis 未启动但未加 `-NoRedis` 时也会自动降级并提示。

> 若 `pwsh` 可用，也可以用 `pwsh -File scripts\start.ps1` 等；本项目脚本已做 UTF-8 BOM 处理，可直接在 Windows PowerShell 5.1 运行。

### 演示账号

所有演示账号密码均为 `123456`。

| 角色 | 账号 | 姓名 | 登录后入口 |
| --- | --- | --- | --- |
| 客户 | `customer` | 林晓雨 | 用户端 |
| 管理员 | `admin` | 颐护管理员 | `/admin` |
| 服务者（养老护理 / 陪诊） | `elder01` | 王建国 | `/staff` |
| 服务者（伤口造口护士） | `nurse01` | 林芷若 | `/staff` |
| 服务者（康复治疗师） | `rehab01` | 周明远 | `/staff` |
| 服务者（母婴护理师） | `maternity01` | 陈慧兰 | `/staff` |
| 服务者（家政师） | `house01` | 苏小满 | `/staff` |
| 服务者（护士 / 健康管理师） | `nurse02` | 许安然 | `/staff` |

演示账号登录页提供「客户体验 / 管理员 / 服务者」一键填充，其他服务者账号可手动输入登录。

### 推荐体验路线

1. 用 `customer` 登录：浏览服务 → 预约「伤口换药与造口护理」 → 选择地址、日期、林建国（父亲）健康档案 → 提交并模拟支付。
2. 用 `admin` 登录：进入「订单管理」→ 待派单 → 为新订单派单给林芷若；可顺手处理演示订单中的退款审核。
3. 用 `nurse01` 登录：在服务者工作台确认接单 → 开始服务 → 填写服务记录并完成。
4. 回到 `customer`：在订单详情查看服务记录并发表评价。
5. 用 `admin` 查看「经营总览」，可以看到刚才全流程产生的新增实收、完成订单、服务者排行与评价。

## 服务与端口

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| `hai-gateway` | 9000 | 统一 `/api/**` 入口、JWT 校验、角色控制、CORS |
| `hai-auth` | 9001 | 登录注册、用户、地址、家庭健康档案、收藏、后台用户管理 |
| `hai-catalog` | 9002 | 服务分类 / 服务、商品分类 / 商品、套餐、库存预占与释放 |
| `hai-trade` | 9003 | 购物车、订单、支付记录、退款、评价、经营看板 |
| `hai-care` | 9004 | 服务者档案、派单、接单、开始 / 完成服务、服务记录 |
| 前端预览 | 4178 | 生产构建后的 Vite Preview，代理 `/api` 到 9000 |
| 前端开发 | 5178 | 仅 `-Dev` 模式使用 |
| Redis（可选） | 6379 | 登录限流计数、令牌撤销、幂等占位、未支付 ZSET、目录缓存；本机示例密码 `123456`，生产需替换 |

各服务健康检查：`http://127.0.0.1:<端口>/actuator/health`。

运行日志与 PID 位于 `.runtime/logs`、`.runtime/pids`；数据库文件位于 `data/`。这些目录都被 `.gitignore` 忽略。

### Redis 增强一览

| 能力 | Redis 实现 | Redis 不可用 / `-NoRedis` 时 |
| --- | --- | --- |
| 登录 IP 限流 | 网关固定一分钟窗口计数 `yihu:gateway:login-rate:{ip}:{minute}`，默认 30 次/分钟，超限 HTTP 429 | 跳过限流，保持原有登录流程 |
| 登录失败锁定 | Auth 对账号记录失败次数 `yihu:auth:login:fail:{account}`，5 次失败后锁定 10 分钟（TTL 自动解除） | 退化为仅返回密码错误，不锁定 |
| 退出 / 停用令牌失效 | JWT 新增 `jti`、`iatMs`；退出写入 `yihu:auth:revoked:{jti}`；账号停用写入 `yihu:auth:user-revoked:{userId}`，网关据此拒绝旧令牌 | 恢复无状态 JWT：本地退出正常，旧令牌在有效期内仍有效 |
| 下单幂等 | 前端每次结算生成 `Idempotency-Key`；Trade 存 `yihu:trade:order:idem:{userId}:{key}`，成功订单同时在 `care_order.idempotency_key` 唯一落库；并发重复请求等待并返回同一笔订单 | 依靠数据库唯一索引 + 下单前查询防重；极端并发重复请求返回 409 提示 |
| 未支付超时取消 | 新订单写入 `yihu:trade:unpaid` ZSET（score=支付截止时间）；Trade 调度任务取到期项，条件更新订单为 `CANCELLED` 并释放库存 / 名额；5 分钟 DB 补偿扫描兜底 | 每次清理任务直接扫描数据库；耗时略增但最终结果一致 |
| 服务目录读缓存 | Catalog 的首页 / 分类 / 服务列表与详情 / 商品 / 套餐缓存到 `yihu:catalog:*`，TTL 5–60 分钟；服务、商品、库存写操作主动失效 | NoOpCacheManager，不生成缓存键，所有读请求直接访问数据库 |

默认未支付订单的支付时限为 **60 分钟**（`HAI_UNPAID_TIMEOUT_SECONDS=3600`）；说明文案与前端提示按默认时限展示。Redis 故障时认证增强采用 fail-open（短暂跳过，5 秒后重试），缓存读写失败自动回源数据库；订单、库存与支付流水始终以数据库最终状态为准。

## 测试与验证

### 已执行并通过

| 检查 | 命令 | 结果 |
| --- | --- | --- |
| 后端 Maven 打包 | `mvn -DskipTests package` | 7 个模块（父 POM + common + 5 个服务）`BUILD SUCCESS` |
| 前端类型检查 + 构建 | `cd frontend && npm run build` | `vue-tsc --noEmit` 通过，Vite 产物构建成功 |
| API 全链路冒烟 | `node scripts\smoke-test.mjs` | **105 项通过，0 项失败**（Redis 启用与 `-NoRedis` 两种模式均通过） |
| Redis 增强测试 | `node scripts\redis-enhancement-test.mjs` | **72 项通过，0 项失败**（缓存 / 限流 / 锁定 / 撤销 / 幂等） |
| 超时取消（Redis 通道） | 短超时启动 + `HAI_EXPECT_REDIS=1 node scripts\unpaid-cancel-test.mjs` | **12 项通过，0 项失败** |
| 超时取消（无 Redis 降级） | `start.ps1 -ResetData -NoRedis` 后运行 `node scripts\unpaid-cancel-test.mjs` | **9 项通过，0 项失败**；未生成任何 `yihu:*` Redis 键 |
| 浏览器端到端 | Playwright + Chrome，指向 4178 预览站点 | **21 项通过，0 项失败**，无控制台错误 / 请求失败 |

API 冒烟覆盖：5 个服务健康检查、公开目录 / 评价、401/403 权限、客户地址与家庭档案、购物车增改删、下单与金额计算、支付、管理员看板、派单、服务者接单 / 开始 / 完成与记录、客户查看记录与评价、重复评价拦截、服务退款驳回再通过、商品库存预占与退款回补、服务 CRUD、服务者新增 / 编辑 / 启停与登录、用户分页、评价回复。

浏览器端到端覆盖：未登录拦截与登录后回跳、服务详情 → 确认订单 → 模拟支付、管理员待派单列表 → 派单、服务者接单 → 开始 → 填写服务记录并完成、客户查看服务记录 → 发表评价、管理员退款审核、移动端导航菜单；所有页面在测试过程中无浏览器报错。

Redis 增强测试覆盖：缓存命中与 TTL、首页 / 服务 / 商品 / 套餐缓存反序列化、服务编辑后缓存主动失效并立即读取新价、IP 限流第 31 次返回 429、连续 5 次密码错误锁定 10 分钟、退出后 `jti` 撤销且旧令牌 401、账号停用即时吊销、重新启用后旧令牌仍失效、相同幂等键顺序重试 / 并发重复请求返回同一订单且不新增多余订单、未支付到期写入 ZSET 与取消后移除等。

> 注意：`smoke-test.mjs`、`redis-enhancement-test.mjs`、`unpaid-cancel-test.mjs` 都会写入测试订单 / 用户 / 评价或临时修改服务价格后还原。执行后如需恢复干净的演示数据，请运行 `scripts\start.ps1 -ResetData`（会同时清理 H2 数据与 `yihu:*` Redis 键）。

### 自行复跑

```powershell
cd D:\Project\yihu-homecare

# 后端构建
mvn -DskipTests package

# 前端构建
cd frontend
npm install
npm run build
cd ..

# 确保服务已启动后，执行 API 冒烟
node scripts\smoke-test.mjs

# Redis 增强测试（先 ResetData 保证种子数据；运行后建议再次 ResetData）
node scripts\redis-enhancement-test.mjs

# 短超时启动后验证自动取消（示例，详见脚本头部注释）
$env:HAI_UNPAID_TIMEOUT_SECONDS='8'
$env:HAI_UNPAID_CLEANUP_INTERVAL_MS='1000'
$env:HAI_UNPAID_CLEANUP_INITIAL_DELAY_MS='1500'
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1 -ResetData
$env:HAI_EXPECT_REDIS='1'
node scripts\unpaid-cancel-test.mjs
```

## 目录结构

```text
yihu-homecare/
├─ backend/
│  ├─ hai-common/        # 统一响应 R、分页结果、业务异常、JWT 工具
│  ├─ hai-gateway/       # Spring Cloud Gateway：路由、CORS、JWT、角色隔离
│  ├─ hai-auth/          # 账户、地址、家庭健康档案、收藏
│  ├─ hai-catalog/       # 服务、商品、套餐、库存预占 / 释放
│  ├─ hai-trade/         # 购物车、订单、支付、退款、评价、看板
│  └─ hai-care/          # 服务者、派单、服务记录
├─ frontend/
│  ├─ src/components/    # 品牌标识、主题插画、卡片、页头页脚、步进器等
│  ├─ src/layouts/       # 用户端 / 个人中心 / 管理后台布局
│  ├─ src/views/         # 用户端、个人中心、管理后台、服务者工作台页面
│  ├─ src/stores/        # 用户登录态、预约清单
│  └─ src/api/           # Axios 拦截器与统一请求封装
├─ scripts/
│  ├─ start.ps1          # 一键停止旧进程、可选构建、重置数据、启动与健康检查
│  ├─ stop.ps1           # 按 PID 文件安全停止本项目进程
│  ├─ redis-helper.mjs   # 零依赖 RESP 探测 / 命名空间清理工具
│  ├─ smoke-test.mjs     # 105 项全链路 API 冒烟脚本
│  ├─ redis-enhancement-test.mjs # 72 项 Redis 增强测试
│  └─ unpaid-cancel-test.mjs     # 未支付超时自动取消测试
├─ docs/
│  ├─ ARCHITECTURE.md    # 架构、数据模型、跨服务时序、集成映射
│  └─ screenshots/       # README 使用的界面截图
├─ data/                 # 运行时 H2 数据库（可 -ResetData）
├─ .runtime/             # 日志、PID、临时运行文件（已忽略）
├─ pom.xml
└─ README.md
```

## 关键设计说明

- **业务同源、场景重构**：不照搬外卖菜品与商城手机，而是把原来的「分类 → 项目 → 套餐 → 购物车 → 订单 → 派单 → 履约 → 评价」能力映射到医疗家政；新增家庭健康档案、上门预约、服务记录与退款审核，让流程贴近居家照护。
- **统一身份与角色边界**：网关校验 JWT 后，只向下游传递可信的 `X-User-Id` / `X-User-Role`；用户、服务者、管理员的工作台入口与接口权限分离。
- **金额与库存以服务端为准**：下单时由 Trade 通过 Catalog 重新解析项目实时价格，按服务端金额写入订单；实物商品在 catalog 内原子预占库存，取消或退款审核通过时释放回补。
- **跨服务状态同步**：管理员派单由 Trade 调 Care 建派单；服务者开始 / 完成由 Care 调 Trade 更新订单状态，Trade 订单详情再聚合 Care 的服务记录。
- **Redis 只做增强，不做最终数据源**：缓存、限流、幂等占位、ZSET 都允许失效或重建；订单金额、库存最终占扣、支付 / 退款状态仍由数据库事务与条件更新保证。下单幂等采用「Redis 占位 + `care_order.idempotency_key` 唯一索引」双重保护；超时取消采用「ZSET 快速通道 + 数据库补偿扫描 + 条件更新」三重保障。
- **模拟支付而非真实支付**：`WECHAT` / `ALIPAY` 仅用于演示状态流和支付记录，不对接真实支付渠道，不产生扣款。
- **医疗边界**：平台提供居家照护与生活服务，不替代医疗机构诊疗；页面与 README 均明确提示急危重症拨打 120。演示健康档案均为虚构数据。

## 配置项（可选）

默认无需配置。如端口或安全参数需要调整，可在启动前设置环境变量：

| 环境变量 | 默认值 | 作用 |
| --- | --- | --- |
| `HAI_DATA_DIR` | 项目 `data` 目录（由启动脚本设置） | H2 数据库目录 |
| `HAI_JWT_SECRET` | 演示默认密钥 | JWT 签名密钥，生产必须更换为至少 32 字节随机值 |
| `HAI_JWT_TTL` | `604800` 秒 | JWT 有效期 |
| `HAI_INTERNAL_KEY` | 演示默认内部凭证 | 服务间内部接口请求头 `X-Internal-Key` |
| `HAI_AUTH_URL` / `HAI_CATALOG_URL` / `HAI_TRADE_URL` / `HAI_CARE_URL` | `http://127.0.0.1:9001` 等 | 网关 / Feign 的服务地址 |
| `HAI_GATEWAY_URL` | `http://127.0.0.1:9000` | 前端开发 / 预览代理目标 |
| `HAI_REDIS_ENABLED` | 启动脚本自动探测后设置 `true` / `false`（直接运行服务时默认 `true`） | 是否启用 Redis 增强；`-NoRedis` 等价于设为 `false` |
| `HAI_REDIS_HOST` / `HAI_REDIS_PORT` / `HAI_REDIS_DATABASE` | `127.0.0.1` / `6379` / `0` | Redis 地址、端口、库号 |
| `HAI_REDIS_PASSWORD` | 启动脚本自动探测；若显式设置则只按该密码尝试 | Redis 认证密码；本机演示 Redis 配置为 `123456`，生产必须修改 |
| `HAI_LOGIN_RATE_LIMIT` | `30` | 每 IP 每分钟登录 / 注册请求数上限（固定窗口） |
| `HAI_LOGIN_MAX_FAILURES` / `HAI_LOGIN_LOCK_SECONDS` | `5` / `600` | 同一账号连续失败锁定阈值与锁定时长 |
| `HAI_UNPAID_TIMEOUT_SECONDS` | `3600` | 待支付订单自动取消时限；测试可设更小值，下限 5 秒 |
| `HAI_UNPAID_CLEANUP_INTERVAL_MS` / `HAI_UNPAID_CLEANUP_INITIAL_DELAY_MS` | `15000` / `15000` | 未支付清理任务（Redis ZSET 快速通道 / DB 降级扫描）间隔与首次延迟 |
| `HAI_UNPAID_RECONCILE_INTERVAL_MS` / `HAI_UNPAID_RECONCILE_INITIAL_DELAY_MS` | `300000` / `60000` | Redis 模式下的数据库补偿扫描间隔与首次延迟 |

## 已知边界与后续扩展

- 当前支付、退款为**演示流程**，没有接入微信支付、支付宝等真实渠道。
- 当前使用 H2 文件库 + 静态网关路由 + 本机单实例 Redis，便于演示与课程验收；若部署为多实例生产环境，建议替换为 MySQL、Nacos 服务发现 / 配置中心、Redis Sentinel / Cluster / 受管 Redis、对象存储和真实支付回调，并为各服务增加链路追踪与集中日志。
- Redis 降级是**可用性优先**的演示策略：Redis 故障期间，限流、失败锁定、令牌撤销与缓存会暂时失效（缓存回源数据库）；已退出 / 已停用的旧令牌在 Redis 恢复前可能重新可用，生产环境应评估安全策略、启用高可用 Redis 并配合网关审计。
- 套餐为种子数据配置，管理后台已提供服务、商品、订单、服务者、用户、评价管理；套餐管理与分类管理可在现有表结构上继续扩展。
- 页面图片为程序化生成的医疗家政主题 SVG 插画，不依赖外网图片，因此离线也能稳定展示。
- 本机当前启动的是 `4178` 预览站点；最终交付时演示数据库已恢复为干净的初始种子数据，Redis 中的旧测试缓存 / 撤销 / 幂等 / 未支付键已清理（页面访问后目录缓存会按需重新生成）。

---

**颐护到家 YIHU HOME CARE** · 医疗家政一体化服务平台 · 2026
