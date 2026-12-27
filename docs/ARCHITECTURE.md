# 颐护到家 · 架构与整合说明

## 1. 整合背景

工作区中已有两组可参考项目：

- `JavaProject01`：Spring Cloud Alibaba 微服务商城（`mall-gateway`、`mall-product`、`mall-user`、`mall-common`）+ Vue 3 / Element Plus 前端，已有 Nacos、OpenFeign、MyBatis-Plus、Vue Router 等微服务与前后端分离结构。
- `source`：以 `sky-take-out`（Spring Boot / MyBatis / Redis，套餐、菜品、订单、员工、工作台、报表）与 `project-rjwm-admin-vue-ts`（Vue 2 + TypeScript + Element UI 管理端）、`mp-weixin` 小程序为代表的餐饮外卖业务，以及 `nginx`、`springcache-demo` 等辅助工程。

这些项目各自具备「商品目录、购物车、订单、分类、套餐、员工、报表」等能力，但业务主题与数据结构彼此割裂。本项目不修改原目录，而是新建 `yihu-homecare`，把两套技术经验与业务能力在**医疗家政**主题下重新建模、重新实现，并保证开箱可运行。

## 2. 设计目标

1. **主题统一**：首页、服务、套餐、商城、预约、订单、履约、评价都围绕「居家康护 + 家政」而非通用电商。
2. **完整闭环**：客户、管理员、服务者三角色的数据与状态在同一条订单生命周期中同步。
3. **技术整合而非简单拼接口**：保留并落地微服务网关 / 服务拆分 / OpenFeign / MyBatis(-Plus) / JWT / Vue 3 + TypeScript + Element Plus 等栈，同时用更现代、可零依赖启动的方式承载。
4. **可运行优先**：一条脚本启动全部服务，健康检查通过后才提示可用；每个服务可独立调试与重启。
5. **清晰的视觉与信息层级**：简洁、温暖、有医疗家政辨识度，适配桌面与手机。

## 3. 系统架构

```mermaid
flowchart TB
    subgraph Client[浏览器]
      C[客户用户端]
      A[管理后台]
      S[服务者工作台]
    end

    Client -->|HTTP /api · Vite proxy| GW
    subgraph Edge[接入层]
      GW[hai-gateway :9000<br/>GlobalFilter：登录限流、JWT、令牌撤销、角色、可信头、CORS]
    end

    subgraph Services[业务微服务]
      AUTH[hai-auth :9001<br/>账户 / 地址 / 家庭档案 / 收藏]
      CAT[hai-catalog :9002<br/>服务 / 商品 / 套餐 / 库存]
      TRADE[hai-trade :9003<br/>购物车 / 订单 / 支付 / 退款 / 评价 / 看板]
      CARE[hai-care :9004<br/>服务者 / 派单 / 服务记录]
    end

    GW --> AUTH
    GW --> CAT
    GW --> TRADE
    GW --> CARE

    TRADE -. OpenFeign .-> AUTH
    TRADE -. OpenFeign .-> CAT
    TRADE -. OpenFeign .-> CARE
    CARE -. OpenFeign .-> AUTH
    CARE -. OpenFeign .-> TRADE

    REDIS[(Redis 5 :6379<br/>限流 / 撤销 / 缓存 / 幂等 / 到期 ZSET)]
    GW -.-> REDIS
    AUTH -.-> REDIS
    CAT -.-> REDIS
    TRADE -.-> REDIS

    AUTH --- DB1[(hai-auth.mv.db)]
    CAT --- DB2[(hai-catalog.mv.db)]
    TRADE --- DB3[(hai-trade.mv.db)]
    CARE --- DB4[(hai-care.mv.db)]
```

### 3.1 模块职责

| 模块 | 职责 | 主要表 |
| --- | --- | --- |
| `hai-common` | `R<T>` 统一响应、`PageResult<T>`、`BizException`、`JwtUtils` | — |
| `hai-gateway` | 路由、CORS、公开路径放行、登录 / 注册 IP 限流、JWT 校验、令牌撤销与账号停用拦截、管理员 / 服务者路径角色校验、下游身份头写入 | — |
| `hai-auth` | 登录注册、登录失败锁定、退出撤销、账号停用旧令牌失效、个人资料、地址、家庭健康档案、收藏、管理员用户启停、内部账号创建与状态同步 | `app_user`、`address`、`family_member`、`favorite` |
| `hai-catalog` | 服务分类 / 服务项目、商品分类 / 商品、套餐与套餐项、解析项目、原子预占 / 释放库存与销量；首页 / 详情 / 列表读缓存与写失效 | `service_category`、`product_category`、`service_item`、`product`、`care_package`、`package_item` |
| `hai-trade` | 购物车、幂等创建订单、支付、取消、超时未支付自动取消、退款申请与审核、完成确认、评价、后台订单 / 评价管理、经营看板聚合 | `cart_item`、`care_order`（含 `idempotency_key`）、`order_item`、`order_log`、`review`、`payment_record` |
| `hai-care` | 服务者档案、公开团队、管理员服务者 CRUD / 启停、派单 / 改派、服务者接单 / 开始 / 完成、服务记录 | `caregiver`、`assignment`、`service_record` |

### 3.2 为什么选择「可本地运行的微服务」

- 相比直接合并成单体，本架构保留了真实的服务边界、独立数据源、跨服务接口和 Feign 调用，能够实际体现微服务技术栈与分布式业务问题（库存预占、状态同步、聚合看板）。
- 相比依赖 Nacos / MySQL 的完整集群，这里使用 **静态地址 + Spring Cloud Gateway + OpenFeign + 每服务独立 H2 文件库**，并按需接入单机 Redis 作为性能与安全增强层；Redis 未启动时自动降级，启动更轻，适合课程设计、演示与本机验收；生产化替代方案见第 10 节。
- JWT 由 Auth 签发（登录 / 注册），Gateway 校验；下游服务相信 Gateway 注入且会清理伪造的 `X-User-Id` / `X-User-Role` 请求头。只有当服务端口直接暴露时才存在绕过网关风险，因此生产上只应暴露 Gateway。
- 内部接口统一 `/internal/**` 前缀，要求 `X-Internal-Key`，不通过 Gateway 对外路由；服务间 Feign 请求由 `RequestInterceptor` 注入该请求头。

## 4. 核心数据模型

### 4.1 auth 服务

- `app_user(id, username, password, nickname, phone, role, status, created_at, updated_at)`
  - `role`：`CUSTOMER` / `STAFF` / `ADMIN`
  - 种子账号密码以 `{noop}123456` 存储，首次登录成功后自动升级为 BCrypt 哈希；新注册 / 新服务者账号直接写 BCrypt。
- `address`：联系人、电话、地区、详细地址、标签、默认标记。
- `family_member`：姓名、关系、性别、年龄、电话、过敏史、既往病史、行动能力、照护备注。
- `favorite`：`(user_id, target_type, target_id)` 唯一，支持服务 / 商品 / 套餐收藏。

### 4.2 catalog 服务

- `service_category`：医疗护理、康复理疗、母婴护理、养老照护、家政服务、家电清洗。
- `service_item`：价格、原价、单位、时长、适合人群、服务内容（`|` 分隔）、服务流程（`|` 分隔）、封面主题、标签、评分、销量、上下架、首页推荐。
- `product_category` 与 `product`：价格、原价、库存、单位、封面主题、标签、销量、上下架、推荐。
- `care_package` 与 `package_item`：套餐价、原价、有效期、亮点、包含的项目类型 / 项目 ID / 数量。

### 4.3 trade 服务

- `cart_item`：`(user_id, item_type, item_id)` 唯一，同一项目累加数量。
- `care_order`：订单号、幂等键 `idempotency_key`（可空、唯一索引 `uk_order_idempotency`，Flyway `V3__order_idempotency.sql`）、用户快照、订单类型（`SERVICE` / `PRODUCT` / `MIXED`）、状态、地址快照、联系人、预约日期与时段、服务对象、健康档案快照、备注、金额、支付方式 / 时间、服务者、退款原因 / 审核说明、取消原因、是否已评价、各时间戳。
- 订单状态：

```text
PENDING_PAYMENT ──支付──> PAID ──派单──> ASSIGNED ──开始服务──> IN_SERVICE ──完成──> COMPLETED
      │  │                 │                 │
      │  └──超时未支付──> CANCELLED（系统，释放库存 / 名额）
      └──取消──> CANCELLED  └──申请退款──────┴──> REFUNDING ──通过──> REFUNDED
                                                     └──驳回──> PAID / ASSIGNED
```

- `order_item`：下单时冻结的项目名称、副标题、单价、数量、小计、时长、分类快照。
- `order_log`：操作日志（创建、支付、派单、改派、开始、完成、评价、申请退款、通过 / 驳回退款、取消）。
- `review`：一条订单最多一条评价（`order_id` 唯一），记录用户、项目、评分、内容、标签、平台回复、显示状态。
- `payment_record`：模拟支付流水，状态 `SUCCESS`。

### 4.4 care 服务

- `caregiver`：与 `app_user` 一对一（`user_id` 唯一），职称、擅长领域、标签、持证信息、简介、从业年限、评分、服务人次、头像底色、接单状态。
- `assignment`：一条订单对应一条有效派单（`order_id` 唯一），保存订单 / 用户 / 地址 / 健康档案 / 项目摘要 / 预约时间等快照，状态 `ASSIGNED` / `ACCEPTED` / `STARTED` / `COMPLETED` / `CANCELLED`，以及接单 / 开始 / 完成时间。
- `service_record`：与 `assignment`、`order_id` 均唯一，保存服务小结、生命体征、健康观察、照护建议、实际时长、服务时间。

## 5. 跨服务核心流程

### 5.1 浏览与购物车

1. Gateway 对公开的 `GET /api/catalog/**`（不含 `/admin/**`）、`GET /api/care/caregivers/**`、`GET /api/trade/reviews/**` 放行。
2. Trade 的购物车详情不保存价格快照，而是对每条购物车记录实时调用 Catalog `/internal/catalog/resolve` 获取名称、价格、库存、状态，返回给前端统一的预约清单。
3. 加购 / 改数量时若项目已下架或实物库存不足，Trade 返回业务错误。

### 5.2 创建订单、金额与库存预占

```mermaid
sequenceDiagram
    participant U as 客户
    participant G as Gateway
    participant T as hai-trade
    participant A as hai-auth
    participant C as hai-catalog

    U->>G: POST /api/trade/orders（地址、日期时段、健康档案、购物车/直购）
    G->>T: 转发（X-User-Id 等）
    T->>A: 获取用户 / 地址 / 家庭成员健康档案
    T->>C: resolve 各项目（实时名称、价格、库存、状态）
    T->>T: 校验预约时间与地址；计算 itemsAmount / payableAmount
    T->>C: reserve（商品原子扣库存并加销量；服务/套餐校验上架并加销量）
    C-->>T: 预占成功（失败则抛 409，事务回滚）
    T->>T: 写 care_order、order_item、order_log，删除已结算购物车行
    T-->>U: 返回 PENDING_PAYMENT 订单与明细
```

- 纯实物商品订单不强制预约时间；包含任意服务 / 套餐时，必须提供不早于当天的日期与上门时段。
- 金额完全由服务端按 Catalog 实时价格计算并向下取两位小数，不信任前端金额。
- Catalog `reserve` 在同一数据库事务内执行：对实物商品使用条件更新 `stock = stock - qty ... WHERE stock >= qty AND status = 1` 防超卖；服务与套餐只校验上架并累加销量。
- Trade 在本地写库异常时会尝试调用 Catalog `release` 做补偿。

### 5.3 支付、取消与退款

- 支付：`PENDING_PAYMENT → PAID`，写 `payment_record` 与订单日志；演示只校验 `WECHAT` / `ALIPAY` 并立即成功。
- 支付使用条件更新 `WHERE id=? AND status='PENDING_PAYMENT'` 抢占状态，自动取消任务与用户支付不会同时成功。
- 取消：仅允许 `PENDING_PAYMENT` 状态的订单；Trade 先以条件更新置为 `CANCELLED`，再调 Catalog `release` 恢复商品库存 / 递减销量并写取消日志；若释放失败，本地事务回滚保持待支付状态，等待重试。
- 申请退款：`PAID` 或 `ASSIGNED` 可申请，记录 `refundPrevStatus` 后置为 `REFUNDING`。
- 管理员驳回：恢复为 `refundPrevStatus`（PAID 或 ASSIGNED），记录处理说明。
- 管理员通过：置为 `REFUNDED`、写 `refundedAt`；调 Catalog `release` 回补库存 / 销量；尝试调 Care 将派单置为 `CANCELLED`。
- 服务开始后（`IN_SERVICE`）或已完成订单不再支持在线自行退款，需联系平台人工处理（演示未实现人工工单）。

### 5.4 派单、服务履约与评价

```mermaid
sequenceDiagram
    participant AD as 管理员后台
    participant T as hai-trade
    participant C as hai-care
    participant S as 服务者工作台
    participant CU as 客户

    AD->>T: POST /api/trade/admin/orders/{id}/dispatch {caregiverId}
    T->>C: POST /internal/care/assignments（订单 / 健康快照 / 预约快照）
    C-->>T: assignment（ASSIGNED）
    T->>T: 订单置 ASSIGNED，写服务者、订单日志
    S->>C: GET /api/care/staff/overview
    S->>C: accept → ACCEPTED
    S->>C: start
    C->>T: POST /internal/trade/orders/{id}/status {IN_SERVICE}
    T-->>C: 订单置 IN_SERVICE，写日志
    C->>C: assignment → STARTED
    S->>C: complete（服务记录）
    C->>C: 写 service_record
    C->>T: POST /internal/trade/orders/{id}/status {COMPLETED}
    T-->>C: 订单置 COMPLETED，写日志
    C->>C: assignment → COMPLETED，服务者累计完成 +1
    CU->>T: GET /api/trade/orders/{id}
    T->>C: GET /internal/care/assignments/order/{orderId}
    C-->>T: assignment + service_record
    CU->>T: POST /api/trade/orders/{id}/review（5 星、内容、标签）
    T->>T: review 插入、order.reviewed=1、写日志
```

- 改派：仅 `ASSIGNED` / `ACCEPTED` 可改派；Care 删除旧派单并创建新派单，新服务者需重新接单；`STARTED` / `COMPLETED` 不可改派。
- 客户也可在订单为 `IN_SERVICE` 时点击「确认服务完成」，Trade 直接置订单 `COMPLETED` 并尝试同步 Care 派单；此时可能没有服务记录，页面会显示相应占位提示。
- 一条订单只能评价一次；评价记录的主项目取订单中第一个服务 / 套餐（或纯商品订单的第一个商品），用于服务详情页展示。

### 5.5 经营看板聚合

`GET /api/admin/dashboard`（仅 ADMIN，路由至 Trade）在 Trade 侧聚合：

- 本地订单统计：有效实收（状态 PAID / ASSIGNED / IN_SERVICE / COMPLETED）、今日实收、订单总数、今日新增、待派单、退款待审核、服务中、今日预约、已完成、完成率。
- 本地 14 天实收趋势、品类销售分布、服务者履约排行、订单状态分布、最近 5 笔订单。
- Auth `/internal/auth/stats`：客户数、本月新增客户。
- Catalog `/internal/catalog/overview` 与 `/low-stock`：服务 / 商品 / 套餐数量、库存偏低商品。
- Care `/internal/care/caregivers`：在岗服务者，与本地履约数据合并为员工排行。

### 5.6 下单幂等与超时未支付自动取消

**下单幂等**：

1. 前端进入确认订单页时生成一次 `Idempotency-Key`（UUID），同一页面内的重试沿用同一个键；请求头传入 `POST /api/trade/orders`。
2. Trade 先校验格式（8–80 位字母、数字、`._:-`），在事务外按 `(user_id, idempotency_key)` 查询已存在订单；存在则直接返回该订单详情，不重复扣库存。
3. 不存在时通过 Redis `SET NX EX 30` 写入占位键 `yihu:trade:order:idem:{userId}:{key}`。如果另一个相同请求正在处理，当前请求每 120ms 轮询一次，最多等待约 3 秒，拿到已提交订单后返回同一结果；超时返回 409「订单正在处理中」。
4. 真正写库的 `createOrder` 用 `TransactionTemplate` 包裹，**等待与幂等查询都在事务外**，避免 MySQL 兼容模式下可重复读快照看不到前一请求提交；成功后保留幂等占位至 TTL，异常时释放占位。成功后订单 `idempotency_key` 落库且有唯一索引，Redis 不可用时仍有数据库最终防重。

**未支付超时自动取消**：

1. 默认支付时限 60 分钟（`app.order.unpaid-timeout-seconds`），创建订单成功后把 `orderId` 以 `createdAt + timeout` 毫秒时间戳写入 Redis ZSET `yihu:trade:unpaid`；支付、用户取消、自动取消时尽量 `ZREM`。
2. `UnpaidOrderCleanupTask` 默认每 15 秒通过 `ZRANGEBYSCORE ≤ now` 取到期订单，调用 `OrderService.cancelExpiredOrder`；后者先检查状态和是否到期，再以 `WHERE id=? AND status='PENDING_PAYMENT'` 条件更新为 `CANCELLED`，成功后调用 Catalog `release`、写「订单已自动取消」日志、移除 ZSET 项。
3. Redis 不可用时，同一清理任务直接查询数据库中已超时的 `PENDING_PAYMENT` 订单；即使 Redis 正常，也默认每 5 分钟做一次数据库补偿扫描，覆盖 ZSET 数据丢失或 Redis 不可用期间创建的订单。
4. 调度参数均可通过 `HAI_UNPAID_*` 环境变量调整；测试用 8 秒超时验证了 Redis 通道 12 项断言与无 Redis 降级 9 项断言，自动取消后库存回补、订单不能再支付。

## 6. 原项目功能与新技术栈的整合映射

| 原项目来源 | 原有能力 / 技术 | 在颐护到家的落地 |
| --- | --- | --- |
| `mall-microservice-rd`（JavaProject01） | Spring Cloud Gateway / OpenFeign / Nacos / MyBatis-Plus / `Result` 统一响应 / 多服务拆分 | 保留并重构为 `hai-gateway` + 4 个业务服务 + OpenFeign；统一响应 `R<T>`；Gateway 承担 JWT 与角色过滤；Nacos 改为静态地址以零配置启动 |
| `mall-product` / `mall-user` / `mall-common` | 商品、分类、用户、购物车；分页；登录 | 商品转为「健康商城」，加入库存状态、封面主题、分类、预占 / 释放；用户加入角色与健康档案、地址、收藏；购物车统一承载服务 / 套餐 / 商品 |
| `mall-microservice-fe`（Vue 3） | Vue 3、Vue Router、Element Plus、Axios、Vite | 前端保持 Vue 3 + Element Plus + Vite，升级为 TypeScript + Pinia，并重做所有页面与视觉系统 |
| `sky-take-out`（source） | Spring Boot + MyBatis + 分类 / 菜品 / 套餐 / 订单 / 员工 / 工作台报表 / 状态流转 | 分类 → 服务 / 商品分类；菜品 → 服务项目；套餐 → 康护套餐与套餐项；员工 → 服务者与服务者账号；订单 → 照护订单；工作台报表 → 经营看板；员工端 → 服务者工作台 |
| `project-rjwm-admin-vue-ts`（Vue 2 + TS） | TypeScript 管理端、分类 / 套餐 / 订单 / 员工 / 统计等后台 | 用 Vue 3 + TypeScript 重建管理后台，并新增派单 / 改派、退款审核、健康档案与评价回复 / 隐藏 |
| `mp-weixin` | 移动端用户界面 | 本次未接入小程序构建，改以响应式 H5 用户端 / 服务者工作台覆盖手机；接口与网关已可复用于后续 uni-app / 小程序 |
| `springcache-demo`、Redis 配置 | 缓存 / 登录态 | 本项目为降低启动门槛改用无状态 JWT 与 H2 本地库；生产扩展可重新引入 Redis 缓存、会话黑名单与限流 |

## 7. 前端信息架构与设计系统

### 7.1 路由与布局

- `/`：用户端公共布局（页头、页脚）。
  - 首页、康护服务列表 / 详情、康护套餐列表 / 详情、健康商城列表 / 详情、康护团队、登录 / 注册。
  - 登录后：预约清单、确认订单、我的订单 / 详情、个人中心（资料 / 地址 / 家庭健康档案 / 收藏）。
- `/admin`：深松绿侧边栏管理后台（仅 ADMIN）。
  - 总览、订单（列表 / 详情）、服务、商品、服务者、用户、评价。
- `/staff`：服务者工作台（仅 STAFF），独立深色顶栏 + 暖色内容区，移动端友好。

### 7.2 设计语言

- **色彩**：深松绿 `#174039` / `#0F2E29` 代表专业与可靠；暖米色 `#F6F2E9` / 米白 `#FFFDF8` 代表家庭温度；珊瑚橙 `#D97858` 作为价格与主行动强调；金棕与薄荷绿作为辅助。
- **字体**：标题使用衬线字体栈（Noto Serif SC / Songti SC / SimSun），正文使用 PingFang SC / Microsoft YaHei，形成「温和、可信赖」的气质。
- **插画**：`ArtPanel.vue` 以 lucide 线性图标 + 分层渐变、同心圆、脉冲线、倾斜小卡片生成统一主题插画，不依赖外部图片，离线可用。
- **组件化**：`BrandMark`、`ArtPanel`、`ServiceCard`、`ProductCard`、`PackageCard`、`StatusBadge`、`SectionHeading`、`EmptyState`、`QuantityStepper` 统一风格。
- **响应式**：主要断点 1080 / 900 / 640px，移动端菜单、底部堆叠卡片、管理表格横向滚动与触控友好的按钮尺寸。
- **可访问性**：语义标签、表单 label、图片替代文本 / `aria-label`、键盘焦点可见、`prefers-reduced-motion` 减弱动效。

## 8. 安全与数据保护

当前为演示项目，已做的基本措施：

- 登录密码使用 BCrypt；种子 `{noop}` 仅在首次登录校验后自动升级，不长期保留明文。
- JWT 使用 HS256，至少 32 字节密钥；Gateway 过滤非法 / 过期令牌，拒绝角色越权。
- JWT 包含 `jti` 与毫秒级签发时间 `iatMs`；退出登录把 `jti` 写入 Redis 撤销名单，账号被停用时写入用户级失效标记，Gateway 校验后立即拒绝旧令牌。
- 登录 / 注册接口按 IP 做 1 分钟固定窗口限流（Redis 不可用时 fail-open）；同一账号连续 5 次密码错误后临时锁定 10 分钟，成功登录后清除失败计数。
- Gateway 会移除客户端传入的 `X-User-Id` / `X-User-Role` 并重写；普通用户不能直接访问管理员接口。
- 订单查询校验 `userId` 归属；地址、家庭成员、购物车均按 `userId` 校验。
- 健康档案仅在客户主动选择关联订单时，以快照形式对该订单服务者展示必要信息，面向客户端有隐私说明。
- 前端无 `v-html`，渲染文本由 Vue 转义；后端参数使用 Jakarta Validation 与 MyBatis 参数绑定。

**演示边界**：默认 JWT 密钥、内部接口凭证、本机演示 Redis 密码、模拟支付、H2 文件库与实例直连地址仅用于本机演示；公网或生产部署前必须更换密钥、关闭 9001–9004 外网访问、使用 HTTPS、可信来源校验、真实支付签名校验与审计日志，并为 Redis 设置独立强密码。

## 9. Redis 增强设计

### 9.1 定位与原则

- **增强层，不是系统记录源**：订单、订单项、库存、支付流水、退款、服务记录与健康档案的最终状态始终在数据库；Redis 中数据允许丢失 / 过期 / 重建。
- **先用显式开关，再做运行期熔断**：`app.redis.enabled` 由 `HAI_REDIS_ENABLED` 控制（`start.ps1` 自动探测后设置，`-NoRedis` 强制关闭）。运行中单个能力出错时记录一次告警并把该服务 Redis 调用熔断 5 秒，认证增强 fail-open、缓存回源数据库、定时任务回退数据库扫描。
- **缓存只读多写少数据**：服务目录、商品、套餐、首页聚合进入 Redis，使用 JDK 序列化，分缓存设置 5–60 分钟 TTL；服务 / 商品 / 库存更新和预占 / 释放时清空相关缓存。订单列表、经营看板、健康档案、购物车和库存最终占扣不缓存。
- **幂等与取消以数据库兜底**：Redis 幂等占位最短保留 30 秒；成功创建的订单将幂等键写入 `care_order.idempotency_key` 唯一索引；超时取消以条件更新 + Catalog 释放 + ZSET / DB 双通道完成。

### 9.2 Redis 键设计

| 键 / 前缀 | 类型 | TTL | 写入方 | 读取 / 清理方 |
| --- | --- | --- | --- | --- |
| `yihu:gateway:login-rate:{ip}:{minute}` | String 计数 | 75 秒 | Gateway | Gateway 固定窗口计数，超过 `app.redis.login-rate-limit` 返回 429 |
| `yihu:auth:login:fail:{account}` | String 计数 | 登录锁定秒数（默认 600） | Auth 登录失败 | Auth 登录成功 / 超时自动清除 |
| `yihu:auth:revoked:{jti}` | String `"1"` | 令牌剩余有效期 | Auth `/api/auth/logout` | Gateway 鉴权 |
| `yihu:auth:user-revoked:{userId}` | String 毫秒时间戳 | 令牌 TTL + 1 小时 | Auth 停用账号 | Gateway 拒绝 `iatMs <= 时间戳` 的旧令牌，重新启用后新令牌可正常使用 |
| `yihu:trade:order:idem:{userId}:{key}` | String `"1"` | 30 秒 | Trade 下单 | Trade 防并发重复；失败时释放，成功时保留至 TTL |
| `yihu:trade:unpaid` | ZSET，member=orderId，score=支付截止毫秒 | 无键 TTL，成员随支付 / 取消移除 | Trade 创建订单 | Trade `UnpaidOrderCleanupTask` 按 score 扫描到期订单 |
| `yihu:catalog:catalogHome::home` 等 | 缓存（JDK 序列化） | 首页 10 分钟、分类 60 分钟、服务 15 分钟、商品 5 分钟、套餐 30 分钟 | Catalog 读接口（Spring Cache） | Catalog 写接口 / 库存预占释放 `@CacheEvict(allEntries=true)`；`-ResetData` 清理 `yihu:*` |

### 9.3 各服务改造点

| 服务 | 新增 / 修改 | 说明 |
| --- | --- | --- |
| `hai-common` | `JwtPayload` 新增 `jti`、`issuedAtMillis`、`expiresAt`；`JwtUtils` 生成与解析对应声明；`PageResult` 可序列化 | 支撑令牌撤销与缓存结果序列化 |
| `hai-gateway` | `GatewayRedisService`、`LoginRateLimitFilter`、`AuthGlobalFilter` 令牌撤销检查；`spring-boot-starter-data-redis-reactive` | 网关成为限流与撤销校验的集中入口，Redis 故障时 fail-open |
| `hai-auth` | `RedisSecurityService`、`/api/auth/logout`、登录失败锁定、停用账号时吊销旧令牌；`spring-boot-starter-data-redis` | 退出 / 停用后旧令牌立即 401 |
| `hai-catalog` | `CatalogCacheConfig`（Redis / NoOp CacheManager、CacheErrorHandler、KeyGenerator）、`CatalogService` 的 `@Cacheable` / `@CacheEvict`、实体与视图可序列化、`spring-boot-starter-data-redis` / `spring-boot-starter-cache` | 目录读缓存及写后失效；关闭 Redis 时不缓存 |
| `hai-trade` | `TradeRedisService`、`UnpaidOrderCleanupTask`、`OrderService` 幂等包装 / 条件更新 / `cancelExpiredOrder`、`OrderController` 接收 `Idempotency-Key`、Flyway `V3__order_idempotency.sql`、`@EnableScheduling`、`spring-boot-starter-data-redis` | 幂等 + 超时取消；事务模板包住真实写库，避免等待逻辑在 REPEATABLE_READ 快照中看不到前一个并发请求的提交 |
| 前端 | 用户 Store 的 `logout()` 调用 `/api/auth/logout`（失败仍清理本地登录态）；Checkout 为每次结算生成并发送 `Idempotency-Key`；待支付订单提示 60 分钟支付时限 | 契合退出吊销、幂等重试与超时取消 |
| 脚本与测试 | `redis-helper.mjs`、`start.ps1 -NoRedis` / Redis 自动探测 / 重置时清 `yihu:*`、`redis-enhancement-test.mjs`、`unpaid-cancel-test.mjs` | 零额外依赖的 RESP 工具与两套模式自动化验证 |

### 9.4 降级矩阵

| 场景 | Redis 正常 | `-NoRedis` / Redis 不可用 |
| --- | --- | --- |
| 网关登录限流 | 生效，超限 HTTP 429 + `Retry-After: 60` | 直接放行到 Auth |
| 登录失败锁定 | 5 次错误后锁定 10 分钟 | 仅校验密码，不锁定 |
| 退出 / 停用令牌 | 旧令牌立即拒绝 | 本地退出；旧令牌有效期内仍可用（生产需高可用 Redis 或数据库令牌版本兜底） |
| 目录读 | 命中 Redis，写操作主动失效；运行中故障回源 DB | NoOpCacheManager，每次直接访问数据库 |
| 下单幂等 | Redis 占位 + DB 唯一索引；并发重复等待后返回同一订单 | DB 前置查询 + 唯一索引；极端同时提交可能返回 409「相同请求已提交」 |
| 未支付超时取消 | ZSET 快速通道约 15 秒内处理 + 5 分钟 DB 补偿 | 每次清理任务 DB 扫描（默认 15 秒间隔） |
| 健康检查 | 5 个服务 `UP`；Redis 故障不会导致启动失败 | 5 个服务仍 `UP`，启动脚本自动提示降级模式 |

## 10. 生产化演进建议

1. **数据与中间件**：H2 替换为 MySQL 8（按服务分库）；Flyway 迁移可沿用；当前单机 Redis 替换为 Redis Sentinel / Cluster 或云上受管 Redis，设置强密码、TLS 与独立实例；可选 Nacos 服务发现与配置中心，替代静态 `clients.*.url`。
2. **支付与售后**：接入微信支付 / 支付宝异步回调、退款审批流与支付流水对账；引入独立的退款单、发票与工单模块。
3. **可靠性与一致性**：引入消息队列 / 本地消息表把库存预占补偿、支付成功后的派单通知、完成后回访提醒做成可靠事件；Feign 调用增加重试与熔断（Resilience4j / Sentinel）；令牌撤销可增加数据库版本号兜底，避免 Redis 故障期间失效策略失效。
4. **文件与内容**：服务者 / 商品真实图片上传至对象存储，保留当前主题插画作为兜底。
5. **运营功能**：优惠券、会员等级、积分、分销、排班、服务者日程与地区服务范围、消息中心、套餐管理、细粒度 RBAC。
6. **可观测性**：Spring Boot Actuator + Micrometer + Prometheus / Grafana；网关访问日志、traceId 透传与异常告警。
7. **质量保障**：在现有 API 冒烟、Redis 增强、未支付取消、浏览器 E2E 的基础上，补充 Testcontainers 集成测试、契约测试并接入 CI。

## 11. 运行与验证摘要

- 后端：`mvn -DskipTests package` 构建父 POM + 6 个子模块成功。
- 前端：`npm run build`（`vue-tsc --noEmit && vite build`）通过。
- API 冒烟：`node scripts/smoke-test.mjs` 105 项通过。
- Redis 增强：`node scripts/redis-enhancement-test.mjs` 72 项通过（开启 Redis 模式）。
- 未支付自动取消：Redis ZSET 快速通道 12 项通过；无 Redis 数据库降级模式 9 项通过。
- 降级回归：`-NoRedis` 下 API 冒烟 105 项通过，运行期间 Redis 未产生任何 `yihu:*` 键。
- 浏览器端到端：Playwright + Chrome 21 项通过、0 项控制台错误 / 请求失败；覆盖从预约到派单、服务履约、服务记录、评价与退款审核。
- 启动：`scripts/start.ps1` 探测 Redis、按需清理 H2 与 `yihu:*` 键、顺序启动 5 个 Java 服务与 Vite Preview，并等待所有健康检查通过；`scripts/stop.ps1` 根据 `.runtime/pids` 安全停止。
