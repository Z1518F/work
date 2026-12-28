# 校园场地预约管理系统（Campus Venue Reservation）

> 《工业互联网应用系统后端技术》课程设计 —— Vue 3 + Spring Boot 3 前后端分离 Web 系统

## 1. 项目简介

- **题目名称**：校园场地预约管理系统的设计与实现
- **解决的问题**：高校的教室、报告厅、体育场馆等场地目前多靠人工登记或电话预约，存在信息不透明、时间冲突难以及时发现、审批过程缺少留痕等问题。本系统把场地信息、预约申请、审批与使用记录集中到一个平台：普通用户可在线查看场地并提交预约，场地管理员在线审批与标记完成，超级管理员通过 RBAC 配置用户、角色与接口级权限。
- **目标用户**：在校学生与教职工（普通用户）、场地管理人员（场地管理员）、信息化管理人员（超级管理员）。
- **核心特性**：
  - 注册 / 登录 / 退出：BCrypt 加盐哈希存储密码，JWT 携带 `jti`，退出时写入 Redis 黑名单使旧 Token 立即返回 401；
  - RBAC：用户、角色、权限、用户-角色、角色-权限 5 张表，3 个角色、20 项接口级权限，`@PreAuthorize` 后端强制校验，权限修改后下一次请求即时生效，服务层做数据归属校验防止水平越权；
  - 业务：场地分类、场地、预约 3 个业务实体，预约 `PENDING → APPROVED → COMPLETED` 跨角色状态流转，非法跳转返回 HTTP 409 并写入状态流转日志；
  - 工程：统一响应 `{code, message, data}`、全局异常处理、参数校验、服务端分页与筛选、SpringDoc 在线接口文档、`schema.sql` / `data.sql` 一键建库。

### 仓库目录

```
campus-venue/
├── README.md                     # 本文档
├── docs/
│   ├── prompts.md                # AI 使用说明与核心提示词原文
│   └── images/                   # README 引用的架构图、时序图、ER 图
├── backend/                      # Spring Boot 3.2.5 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/campus/venue/...
│       └── resources/
│           ├── application.yml
│           ├── db/schema.sql     # 建库建表脚本（9 张表）
│           ├── db/data.sql       # 角色、权限、演示账号、场地种子数据
│           └── mapper/*.xml      # 权限查询、预约分页、冲突检测与统计 SQL
└── frontend/                     # Vue 3 + Vite + Element Plus 前端（演示用）
    ├── package.json
    ├── vite.config.js
    └── src/...
```

## 2. 信息表

| 姓名 | 学号 | 负责模块 | 主要文件/目录 |
| --- | --- | --- | --- |
| 【请填写姓名】 | 【请填写学号】 | 全部（独立完成） | `backend/`、`frontend/`、`docs/`、`README.md` |

## 3. 技术栈

| 层次 | 技术 / 框架 | 版本 |
| --- | --- | --- |
| JDK | OpenJDK（Eclipse Temurin / Amazon Corretto 均可） | 17 |
| 后端框架 | Spring Boot | 3.2.5 |
| 安全框架 | Spring Security（`@EnableMethodSecurity` + `@PreAuthorize`） | 6.2.x（随 Spring Boot 3.2.5 管理） |
| 持久层 | MyBatis-Plus（`mybatis-plus-spring-boot3-starter`） | 3.5.6 |
| 数据库 | MySQL（InnoDB、utf8mb4） | 8.0.x |
| 缓存 | Redis（JWT 黑名单） | 7.x |
| JWT | jjwt-api / jjwt-impl / jjwt-jackson | 0.12.5 |
| 接口文档 | SpringDoc OpenAPI（Swagger UI） | 2.3.0 |
| 构建工具 | Maven | 3.9.x |
| 辅助库 | Lombok、MySQL Connector/J（版本由 Spring Boot 管理） | — |
| 前端 | Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios | Vue 3.4、Vite 5.3、Element Plus 2.7、Pinia 2.1、Vue Router 4.3、Axios 1.7 |
| 前端运行环境 | Node.js | 18 及以上（开发时使用 20.x） |

## 4. 系统架构

### 4.1 总体架构

![系统总体架构图](docs/images/architecture.png)

浏览器访问 Vue 3 单页应用；开发环境由 Vite 将 `/api` 代理到后端 `http://localhost:8080`，生产环境可用 Nginx 托管静态资源并反向代理 `/api`。后端为 Spring Boot 无状态服务，业务数据保存在 MySQL，JWT 黑名单保存在 Redis。

### 4.2 后端分层与包结构

后端严格按 Controller → Service → Mapper 分层：Controller 只做参数绑定、校验与返回，业务规则、事务和归属校验都在 Service，SQL 在 Mapper（复杂 SQL 位于 `resources/mapper/*.xml`），对外只返回 DTO/VO，不直接暴露数据库实体。

```
com.campus.venue
├── CampusVenueApplication        启动类
├── common                        R、PageResult、ErrorCode、BusinessException、GlobalExceptionHandler、SecurityUtils
├── config                        SecurityConfig、MybatisPlusConfig、JacksonConfig、OpenApiConfig
├── security                      JwtTokenProvider、JwtAuthenticationFilter、LoginUser、RestAuthenticationEntryPoint、RestAccessDeniedHandler
├── controller                    AuthController、UserController、RoleController、PermissionController、
│                                 VenueCategoryController、VenueController、ReservationController、StatsController
├── service / service.impl        AuthServiceImpl、LogoutServiceImpl、UserDetailsServiceImpl、SysUserServiceImpl、
│                                 SysRoleServiceImpl、VenueCategoryServiceImpl、VenueServiceImpl、ReservationServiceImpl、StatsServiceImpl
├── mapper                        SysUserMapper、SysRoleMapper、SysPermissionMapper、SysUserRoleMapper、SysRolePermissionMapper、
│                                 VenueCategoryMapper、VenueMapper、ReservationMapper、ReservationStatusLogMapper
├── entity                        SysUser、SysRole、SysPermission、SysUserRole、SysRolePermission、VenueCategory、Venue、Reservation、ReservationStatusLog
├── dto                           请求参数对象（RegisterDTO、LoginDTO、UserCreateDTO、VenueSaveDTO、ReservationCreateDTO、ReservationQuery 等，带 Bean Validation 注解）
├── vo                            响应展示对象（UserVO、LoginVO、CurrentUserVO、RoleVO、VenueVO、ReservationVO、StatusLogVO、StatsVO 等）
└── enums                         ReservationStatus（预约状态机）
```

![后端分层示意图](docs/images/layers.png)

### 4.3 登录、携带 Token 与权限校验流程

**登录**：`POST /api/auth/login` → `AuthController.login` → `AuthServiceImpl.login` 按用户名查询 `sys_user`，用 `BCryptPasswordEncoder.matches` 校验密码（用户不存在与密码错误抛出同一个 `LOGIN_FAILED`，返回 401 与“用户名或密码错误”）→ `JwtTokenProvider.generateToken(userId, username)` 生成带 `jti`、`sub`、`iat`、`exp` 的 JWT（HMAC-SHA256，默认 2 小时）→ 返回 `LoginVO`（Token、有效期、用户信息、角色编码、权限编码）。

![登录认证时序图](docs/images/login_seq.png)

**携带 Token 访问受保护接口**：

1. 前端 Axios 请求拦截器在请求头附加 `Authorization: Bearer <token>`；
2. `JwtAuthenticationFilter`（继承 `OncePerRequestFilter`，位于 `UsernamePasswordAuthenticationFilter` 之前）解析令牌并校验签名与过期时间；
3. 读取 `jti` 并查询 Redis `auth:blacklist:{jti}`，若存在则不认证（退出后的旧 Token 后续必然返回 401）；
4. 以 `sub`（用户 ID）调用 `UserDetailsServiceImpl.loadUserByUsername`，每次请求都从数据库实时查询用户状态、角色编码与权限编码，组装 `LoginUser` 写入 `SecurityContextHolder`；
5. `AuthorizationFilter` 要求受保护接口必须已认证，未认证由 `RestAuthenticationEntryPoint` 返回 HTTP 401、业务码 40101；
6. Controller 方法上的 `@PreAuthorize("hasAuthority('reservation:approve')")` 等方法级注解做接口鉴权，已登录但权限不足抛出 `AccessDeniedException`，由 `GlobalExceptionHandler` 返回 HTTP 403、业务码 40301；
7. Service 层再做数据归属校验（如 `ReservationServiceImpl.getOwnedReservation`），访问他人数据返回 403。

![鉴权时序图](docs/images/authz_seq.png)

**退出登录**：`POST /api/auth/logout` → `LogoutServiceImpl.logout` 解析令牌剩余有效期，将 `auth:blacklist:{jti}=1` 写入 Redis 并设置同样的 TTL（到期由 Redis 自动清理）。此后携带旧 Token 的请求在第 3 步被识别为黑名单，返回 401。

## 5. RBAC 设计

### 5.1 角色列表

| 角色编码 | 角色名称 | 说明 |
| --- | --- | --- |
| `SUPER_ADMIN` | 超级管理员 | 拥有全部 20 项权限，负责用户、角色与权限配置；内置账号 `admin` 与内置角色受保护，不能禁用或被清空权限 |
| `VENUE_MANAGER` | 场地管理员 | 负责场地分类与场地维护、预约审批通过/驳回/完成、取消预约、查看全部预约与统计 |
| `USER` | 普通用户 | 注册后默认授予；浏览场地、提交与修改本人待审批预约、查看与取消本人预约 |

一个用户可有多个角色（`sys_user_role` 联合主键），用户的有效权限是其所有启用角色所对应权限的并集；权限编码采用“模块:操作”格式（如 `reservation:approve`），直接作为 Spring Security 的 `authority` 使用。

### 5.2 角色 × 权限矩阵（20 项）

| 权限编码 | 说明 | 超级管理员 | 场地管理员 | 普通用户 |
| --- | --- | :---: | :---: | :---: |
| user:list | 分页查询用户 | √ | — | — |
| user:create | 新增用户 | √ | — | — |
| user:update | 修改用户、启用或禁用账号 | √ | — | — |
| user:assign-role | 为用户分配角色 | √ | — | — |
| role:list | 查询角色与全部权限 | √ | — | — |
| role:manage | 新增、修改角色 | √ | — | — |
| role:assign-perm | 为角色分配权限 | √ | — | — |
| venue_category:list | 查询场地分类 | √ | √ | √ |
| venue_category:manage | 新增、修改、删除场地分类 | √ | √ | — |
| venue:list | 分页查询场地 | √ | √ | √ |
| venue:detail | 查看场地详情 | √ | √ | √ |
| venue:manage | 新增、修改、删除场地 | √ | √ | — |
| reservation:create | 提交预约、修改本人待审批预约 | √ | √ | √ |
| reservation:list | 查询有权限范围内的预约列表与详情 | √ | √ | √ |
| reservation:view:all | 查看全部用户的预约 | √ | √ | — |
| reservation:cancel | 取消预约 | √ | √ | √ |
| reservation:approve | 审批通过预约 | √ | √ | — |
| reservation:reject | 审批驳回预约 | √ | √ | — |
| reservation:complete | 完成预约 | √ | √ | — |
| stats:view | 查看预约统计 | √ | √ | — |

> 场地与分类的**查询**接口允许匿名访问（便于游客浏览）；所有**写**接口、预约相关接口和 `/api/auth/me` 都要求登录并按上表校验权限。矩阵初始化数据见 `backend/src/main/resources/db/data.sql`。

### 5.3 权限校验在代码中的实现位置

| 环节 | 实现位置 |
| --- | --- |
| 权限查询 SQL（按用户 ID 实时查询，不缓存） | `mapper/SysPermissionMapper.xml` 的 `selectRoleCodes`、`selectPermCodes`；`mapper/SysPermissionMapper.java` |
| 登录时装配角色与权限 | `service/impl/AuthServiceImpl.java` → `login()`；`vo/LoginVO.java` |
| 每次请求重新加载用户、角色、权限 | `security/JwtAuthenticationFilter.java` → `service/impl/UserDetailsServiceImpl.java` → `security/LoginUser.java` |
| 接口级鉴权（无权限 403） | 各 Controller 方法上的 `@PreAuthorize("hasAuthority('...')")`；`config/SecurityConfig.java` 启用 `@EnableMethodSecurity` |
| 401 / 403 统一响应 | `security/RestAuthenticationEntryPoint.java`、`security/RestAccessDeniedHandler.java`、`common/GlobalExceptionHandler.java` |
| 数据归属校验（防水平越权） | `service/impl/ReservationServiceImpl.java` 的 `getOwnedReservation()`、`page()`（无 `reservation:view:all` 时强制 `userId = 当前用户`）、`cancel()` |
| 修改角色权限（即时生效） | `controller/RoleController.java` → `service/impl/SysRoleServiceImpl.java` → `assignPermissions()` |
| 为用户分配角色 | `controller/UserController.java` → `service/impl/SysUserServiceImpl.java` → `assignRoles()` |
| 当前用户权限接口 | `controller/AuthController.java` → `GET /api/auth/me` → `AuthServiceImpl.currentUser()` |
| 前端权限展示（仅改善体验） | `frontend/src/directives/perm.js`（`v-perm` 指令）、`frontend/src/router/index.js`（路由守卫）、`frontend/src/store/user.js` |

**即时生效原理**：权限不写死在代码里，也不在服务端缓存；每次请求都由 `UserDetailsServiceImpl` 从数据库重新查询权限集合。管理员修改某角色的权限（或用户角色）后，该用户无需重新登录，下一次请求的 `authorities` 即为新权限；前端在路由守卫中调用 `/api/auth/me` 刷新按钮与菜单。

## 6. 数据库设计

数据库 `campus_venue` 共 9 张表（RBAC 5 张 + 业务 4 张），建表脚本 `backend/src/main/resources/db/schema.sql`，种子数据 `backend/src/main/resources/db/data.sql`。主要联系：用户—角色（多对多）、角色—权限（多对多）、场地分类—场地（一对多）、场地—预约（一对多）、用户—预约（一对多）、预约—状态日志（一对多）。

![系统数据库 E-R 图](docs/images/er.png)

| 表名 | 类别 | 用途说明 |
| --- | --- | --- |
| `sys_user` | RBAC | 用户账号、BCrypt 密码哈希、姓名、邮箱、电话、启用状态；`username`、`email` 唯一 |
| `sys_role` | RBAC | 角色编码、名称、描述、状态；`code` 唯一 |
| `sys_permission` | RBAC | 权限编码（模块:操作）、名称、所属模块、说明；`code` 唯一 |
| `sys_user_role` | RBAC | 用户—角色多对多关联，联合主键 `(user_id, role_id)` |
| `sys_role_permission` | RBAC | 角色—权限多对多关联，联合主键 `(role_id, permission_id)` |
| `venue_category` | 业务 | 场地分类（教室、报告厅、体育场馆等），含排序字段；`name`、`code` 唯一 |
| `venue` | 业务 | 场地信息，外键 `category_id → venue_category.id`，记录容量、位置与可预约状态；`code` 唯一 |
| `reservation` | 业务 | 预约单，关联场地、申请人、审批人，记录起止时间、状态、审批意见；`reservation_no` 唯一，组合索引 `(venue_id, status, start_time, end_time)` 用于冲突检测 |
| `reservation_status_log` | 业务 | 预约状态流转日志：原状态、目标状态、操作人、备注、时间；`reservation_id` 外键（级联删除） |

所有业务表含 `created_at` / `updated_at`（`DEFAULT CURRENT_TIMESTAMP` / `ON UPDATE CURRENT_TIMESTAMP`），所有表使用 InnoDB 与 utf8mb4。

## 7. 功能清单

| 角色 | 已实现功能 |
| --- | --- |
| 游客 | 注册账号（默认 `USER` 角色）；登录；浏览、筛选、分页查看场地与分类 |
| 普通用户 `USER` | 上述全部 + 查看当前用户信息/角色/权限（`/api/auth/me`）；提交预约申请（时间合法性、时间冲突校验）；查看本人预约列表、详情与状态流转日志；修改本人待审批预约；取消本人待审批或尚未开始的已通过预约；退出登录（旧 Token 立即失效） |
| 场地管理员 `VENUE_MANAGER` | 普通用户全部功能 + 场地分类的新增/修改/删除；场地的新增/修改/删除；查看全部用户预约；审批通过（审批前二次检测冲突）；审批驳回（必须填写原因）；将已通过预约标记为已完成；取消任意待审批或尚未开始的已通过预约；查看统计概览 |
| 超级管理员 `SUPER_ADMIN` | 场地管理员全部功能 + 用户分页查询/新增/编辑/启用禁用/分配角色；角色列表、新增、编辑；查询全部权限；为角色分配权限（`VENUE_MANAGER`、`USER` 及自定义角色，下一次请求即时生效）；统计概览 |

**未完成或已知问题（如实列出）**

1. 预约记录不做物理删除，只提供“取消”（`POST /api/reservations/{id}/cancel`），保留历史统计与状态日志；场地只有在没有任何预约记录时才允许删除。
2. 未提供角色删除、权限项新增接口：内置角色与 20 项权限由 `data.sql` 初始化，避免误删导致权限矩阵不完整；角色可停用（`status=0`），停用后该角色不再参与权限计算。
3. 未实现消息通知、到期提醒、候补队列与周期性预约。
4. 统计模块只提供“概览”计数（状态分布、各场地预约数量、近期预约 5 条），没有按时间维度的图表与导出。
5. 并发控制采用 `SELECT ... FOR UPDATE` 对 `venue`、`reservation` 行加锁，未做 JMeter 等压力测试，也没有相应压测数据。
6. 自动化测试只有状态机的 JUnit 单元测试（`ReservationStatusTest`），其余接口通过 Postman 与 Swagger UI 手工验证。
7. 前端只完成了课程演示所需页面（登录注册、场地浏览、我的预约、预约审批、场地管理、用户管理、角色权限、统计概览），未做专门的移动端适配与单元测试。

## 8. 接口文档

启动后端后访问 **Swagger UI**：<http://localhost:8080/swagger-ui.html>（OpenAPI JSON：`http://localhost:8080/v3/api-docs`）。点击页面右上角 **Authorize**，填入登录获得的 Token 即可在线调试需要认证的接口。

### 8.1 认证与权限管理接口

| 序号 | 方法与路径 | 所需权限 | 说明 |
| --- | --- | --- | --- |
| 1 | `POST /api/auth/register` | 公开 | 注册账号，校验用户名和邮箱唯一，默认分配 `USER` 角色 |
| 2 | `POST /api/auth/login` | 公开 | 登录，返回 Token、用户信息、角色编码与权限编码 |
| 3 | `POST /api/auth/logout` | 登录 | 将当前令牌的 `jti` 写入 Redis 黑名单 |
| 4 | `GET /api/auth/me` | 登录 | 返回当前用户信息、角色列表与权限列表 |
| 5 | `GET /api/users` | `user:list` | 分页查询用户，支持 `keyword` 与 `status` 筛选 |
| 6 | `POST /api/users` | `user:create` | 新增用户并为其分配角色 |
| 7 | `PUT /api/users/{id}` | `user:update` | 修改用户资料，启用或禁用账号 |
| 8 | `PUT /api/users/{id}/roles` | `user:assign-role` | 为用户分配一个或多个角色 |
| 9 | `GET /api/roles` | `role:list` | 查询角色列表及其权限 ID |
| 10 | `POST /api/roles` | `role:manage` | 新增角色 |
| 11 | `PUT /api/roles/{id}` | `role:manage` | 修改角色名称、描述与状态 |
| 12 | `PUT /api/roles/{id}/permissions` | `role:assign-perm` | 为角色分配权限，下一次请求即时生效 |
| 13 | `GET /api/permissions` | `role:list` | 查询全部权限，用于角色权限配置 |

### 8.2 场地与预约业务接口

| 序号 | 方法与路径 | 所需权限 | 说明 |
| --- | --- | --- | --- |
| 1 | `GET /api/venue-categories` | 公开 | 查询全部场地分类 |
| 2 | `POST /api/venue-categories` | `venue_category:manage` | 新增场地分类 |
| 3 | `PUT /api/venue-categories/{id}` | `venue_category:manage` | 修改场地分类 |
| 4 | `DELETE /api/venue-categories/{id}` | `venue_category:manage` | 删除分类，存在场地引用时拒绝（409 / 40903） |
| 5 | `GET /api/venues` | 公开 | 分页查询场地，支持 `categoryId`、`keyword`、`status`、`minCapacity` 筛选 |
| 6 | `GET /api/venues/{id}` | 公开 | 查看场地详情 |
| 7 | `POST /api/venues` | `venue:manage` | 新增场地 |
| 8 | `PUT /api/venues/{id}` | `venue:manage` | 修改场地信息 |
| 9 | `DELETE /api/venues/{id}` | `venue:manage` | 删除场地，存在预约记录时拒绝（409 / 40904） |
| 10 | `POST /api/reservations` | `reservation:create` | 提交预约申请，校验时间合法性与时间冲突（409 / 40902） |
| 11 | `GET /api/reservations` | `reservation:list` | 分页筛选预约（`status`、`venueId`、`startDate`、`endDate`、`keyword`）；无 `reservation:view:all` 时仅返回本人预约 |
| 12 | `GET /api/reservations/{id}` | `reservation:list` | 查看预约详情，执行数据归属校验 |
| 13 | `PUT /api/reservations/{id}` | `reservation:create` | 修改本人待审批预约，重新检测时间冲突 |
| 14 | `POST /api/reservations/{id}/cancel` | `reservation:cancel` | 取消待审批或已通过的预约（已通过须早于活动开始），可带 `{"remark": "原因"}` |
| 15 | `POST /api/reservations/{id}/approve` | `reservation:approve` | 审批通过，校验状态与时间冲突 |
| 16 | `POST /api/reservations/{id}/reject` | `reservation:reject` | 审批驳回，请求体 `{"remark": "驳回原因"}` 必填 |
| 17 | `POST /api/reservations/{id}/complete` | `reservation:complete` | 将已通过的预约标记为已完成 |
| 18 | `GET /api/reservations/{id}/logs` | `reservation:list` | 查询预约的状态流转日志（执行数据归属校验） |
| 19 | `GET /api/stats/overview` | `stats:view` | 统计概览：状态分布、场地使用情况与近期预约 |

### 8.3 统一响应与错误码

成功：`{"code": 200, "message": "success", "data": {...}}`；分页数据：`data = {records, total, page, size, pages}`。失败时 HTTP 状态码与业务码对应如下：

| 业务码 | HTTP 状态码 | 含义 | 典型场景 |
| --- | --- | --- | --- |
| 200 | 200 | 成功 | 正常返回数据 |
| 40001 | 400 | 参数校验失败 | 用户名格式错误、结束时间早于开始时间、用户名已存在 |
| 40101 | 401 | 未认证或令牌失效 | 未携带令牌、令牌过期、已退出登录 |
| 40102 | 401 | 账号已被禁用 | 被禁用的账号登录 |
| 40301 | 403 | 无访问权限 | 缺少接口权限或访问他人数据 |
| 40401 | 404 | 资源不存在 | 场地、预约或用户不存在 |
| 40901 | 409 | 非法状态流转 | 对已完成预约再次审批或取消 |
| 40902 | 409 | 预约时间冲突 | 同一场地在所选时段已有有效预约 |
| 50001 | 500 | 服务器内部错误 | 未预期异常，不向前端暴露异常堆栈 |

## 9. 本地运行步骤

### 9.1 环境要求

| 软件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 17 | `java -version` 应显示 17.x |
| Maven | 3.9+ | 用于构建后端（也可用 IDEA 自带的 Maven） |
| MySQL | 8.0+ | 字符集 utf8mb4 |
| Redis | 7.x（5.0+ 均可） | 用于 JWT 黑名单，**必须启动** |
| Node.js | 18+（含 npm） | 仅运行前端时需要 |

### 9.2 一键建库

在仓库根目录执行（Windows 在 cmd / PowerShell 中同样适用），按提示输入 MySQL root 密码：

```bash
mysql -u root -p < backend/src/main/resources/db/schema.sql
mysql -u root -p < backend/src/main/resources/db/data.sql
```

`schema.sql` 会创建数据库 `campus_venue` 并重建 9 张表；`data.sql` 写入 3 个角色、20 项权限、角色权限矩阵、3 个演示账号、3 个分类与 6 个示例场地。也可以把这两个文件依次粘贴到 Navicat / DataGrip 中执行。

### 9.3 启动后端

1. 修改 `backend/src/main/resources/application.yml` 中的数据库账号密码（默认 `root / 123456`）和 Redis 地址（默认 `localhost:6379`，无密码）；
2. 启动 Redis（例如 Windows 下运行 `redis-server`，或 Docker：`docker run -d --name redis -p 6379:6379 redis:7`）；
3. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

看到 `Started CampusVenueApplication` 即成功，默认端口 `8080`。打包运行方式：`mvn -DskipTests package` 后执行 `java -jar target/campus-venue-1.0.0.jar`。

### 9.4 启动前端

新开一个终端：

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 <http://localhost:5173>（Vite 已把 `/api` 代理到 `http://localhost:8080`）。也可在 `frontend` 目录执行 `npm run build`，把 `dist/` 交给 Nginx 托管。

### 9.5 验证清单（约 5 分钟）

1. 打开 <http://localhost:8080/swagger-ui.html>，`POST /api/auth/login` 用 `user / User@123` 登录，复制返回的 `token`，点击 **Authorize** 粘贴；
2. `GET /api/auth/me` 应返回 `USER` 角色与 6 项权限；`POST /api/venues` 应返回 403、业务码 40301；
3. `POST /api/auth/logout` 后用同一个 Token 再调 `GET /api/auth/me`，应返回 401、业务码 40101；
4. 切换到 `manager / Manager@123` 登录，走一遍“提交预约 → 审批通过 → 完成”；用 `user` 的账号访问该预约详情与取消，验证数据归属；对已完成的预约再次审批应返回 409、业务码 40901；
5. 用 `admin / Admin@123` 登录，在“角色权限”里撤销 `VENUE_MANAGER` 的 `venue:manage` 权限，不重新登录，直接用 `manager` 的 Token 再调 `POST /api/venues` 应立即返回 403（权限即时生效）。

## 10. 演示账号

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 超级管理员 | `admin` | `Admin@123` | 全部权限，内置保护：不能被禁用、必须保留超级管理员角色 |
| 场地管理员 | `manager` | `Manager@123` | 场地与分类维护、预约审批/驳回/完成、统计查看 |
| 普通用户 | `user` | `User@123` | 浏览场地、提交与取消本人预约 |

> 密码在数据库中以 BCrypt 哈希保存（`data.sql` 中为预生成的 `$2a$10$...` 哈希值），任何接口都不会返回密码字段。注册的新用户默认授予 `USER` 角色。

## 11. 第三方代码声明

本项目未使用若依（RuoYi）、JeecgBoot、Pig 等全栈脚手架，认证、RBAC、业务代码均为自行编写；未复制其他项目的业务源码。使用的开源依赖均通过 Maven / npm 引入：

| 依赖 | 用途 | 许可 |
| --- | --- | --- |
| Spring Boot、Spring Security、Spring Data Redis、Spring Validation | 后端框架、认证鉴权、Redis 客户端、参数校验 | Apache-2.0 |
| MyBatis-Plus | ORM、分页插件、通用 CRUD | Apache-2.0 |
| jjwt | JWT 生成与解析 | Apache-2.0 |
| SpringDoc OpenAPI | Swagger / OpenAPI 文档 | Apache-2.0 |
| MySQL Connector/J | MySQL JDBC 驱动 | GPLv2（with Universal FOSS Exception） |
| Lombok | 简化实体与 DTO 样板代码 | MIT |
| Vue、Vue Router、Pinia、Vite、Element Plus、Axios | 前端框架、路由、状态管理、构建与 UI 组件 | MIT |

`data.sql` 中 6 个示例场地与 3 个演示账号为自行编写的测试数据。

## 12. AI 使用说明与核心提示词

- **使用的 AI 工具**：AI 编程助手（大语言模型，对话式生成与讲解代码）。
- **使用方式**：AI 用于辅助生成数据库脚本草稿、认证与 JWT 过滤器、RBAC 权限查询、预约状态机、前端页面骨架等样板代码；所有生成内容都经过本人阅读、逐项调整与本地运行验证，核心业务规则、安全配置和数据库约束均由本人根据设计核对后确定。
- **涉及模块**：数据库脚本、认证与 JWT、RBAC 权限、预约状态机与冲突检测、前端页面。
- **核心提示词原文**：见 [docs/prompts.md](docs/prompts.md)（每条注明对应的代码文件与人工修改内容）。

| 序号 | 应用环节 | 核心提示词（摘要） | 对应文件与人工修改 |
| --- | --- | --- | --- |
| 1 | 数据库脚本 | 生成 MySQL 8 的 `schema.sql` 与 `data.sql`：9 个实体、InnoDB、utf8mb4、主键、唯一约束、外键与索引，业务表含 `created_at`、`updated_at` | 生成脚本草稿；人工补充组合索引与联合主键，用 BCrypt 重新生成种子账号密码哈希并逐项核对角色权限矩阵 |
| 2 | 认证与 JWT | 用 Spring Security 6 与 jjwt 0.12 实现注册、登录、退出：BCrypt 存储密码，登录失败统一 401，退出时把 `jti` 写入 Redis 黑名单且 TTL 等于剩余有效期 | 生成 `SecurityConfig`、`JwtTokenProvider`、`JwtAuthenticationFilter`、`AuthServiceImpl`；人工调整过滤器顺序、CORS、401/403 处理器与 Redis 不可用时的失败关闭策略 |
| 3 | RBAC 权限 | 设计 5 表 RBAC，权限编码为“模块:操作”，`@PreAuthorize` 接口鉴权，每次请求从数据库加载角色与权限，修改后即时生效，提供 `/api/auth/me` | 生成权限查询 Mapper XML、角色服务与控制器；人工去掉权限缓存、补充内置管理员保护与角色变更事务 |
| 4 | 预约状态机与冲突检测 | 实现 5 种状态及合法流转表，非法转移返回 409 并写入 `reservation_status_log`；用 `start_time < #{endTime} AND end_time > #{startTime}` 检测冲突，审批前再次检测 | 生成 `ReservationStatus`、`ReservationServiceImpl`、`ReservationMapper.xml`；人工补充数据归属校验、场地行锁、数据归属分页与取消时间限制 |
| 5 | 前端页面 | 用 Vue 3、Vite、Element Plus、Pinia、Axios 实现登录注册、场地浏览、我的预约、预约审批、场地管理、用户管理与角色管理页面，Axios 拦截器附加 Token 并处理 401 | 生成页面骨架与路由；人工调整路由守卫、`v-perm` 按钮权限指令、表单校验规则与错误提示 |

> 提交说明：请把仓库推送到 GitHub / GitLab 并添加任课教师与助教为协作者（仓库 Settings → Collaborators）；本 README 第 2 节的姓名、学号请在提交前填写完整。
