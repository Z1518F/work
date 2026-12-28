# AI 使用说明与核心提示词

- **使用的 AI 工具**：AI 编程助手（大语言模型，对话式问答与代码生成）。
- **总体说明**：AI 主要用于生成样板代码、SQL 草稿和页面骨架；每条提示词生成的结果都经过人工阅读、修改与本地运行验证后再提交。下面列出生成核心代码的提示词原文（或与原文基本一致的整理稿），并注明对应的代码文件和自己所做的修改。

---

## 提示词 1：数据库脚本（schema.sql / data.sql）

**提示词原文**

```text
你是一名 Java Web 开发工程师，请为一个“校园场地预约管理系统”编写 MySQL 8.0 的建库脚本 schema.sql 和种子数据脚本 data.sql。
系统有 9 个实体：用户 sys_user、角色 sys_role、权限 sys_permission、用户角色 sys_user_role、角色权限 sys_role_permission、场地分类 venue_category、场地 venue、预约 reservation、预约状态日志 reservation_status_log。
要求：
1. 字符集 utf8mb4、排序规则 utf8mb4_general_ci、存储引擎 InnoDB，每张表都有主键；
2. 用户名、邮箱、角色编码、权限编码、场地编号、预约单号唯一；外键关联要写清楚；
3. 用户角色、角色权限是联合主键；业务表带 created_at 和 updated_at，默认 CURRENT_TIMESTAMP，更新时自动刷新；
4. 预约表状态字段取值为 PENDING、APPROVED、REJECTED、CANCELLED、COMPLETED；
5. data.sql 写入 3 个角色（SUPER_ADMIN、VENUE_MANAGER、USER）、20 项“模块:操作”格式的权限、角色权限矩阵、3 个演示账号、3 个场地分类和 6 个示例场地。
```

**对应文件**：`backend/src/main/resources/db/schema.sql`、`backend/src/main/resources/db/data.sql`

**人工修改**：AI 给出的草稿中脚本不可重复执行，改为先删子表再删父表后重建；为预约表补充组合索引 `idx_reservation_venue_status_time (venue_id, status, start_time, end_time)` 用于时间冲突检测；用 `BCryptPasswordEncoder` 实际生成 3 个演示账号的 `$2a$10$` 哈希后手工替换；逐行核对角色权限矩阵（超级管理员 20 项、场地管理员 13 项、普通用户 6 项）；把外键动作统一为 `reservation_status_log` 级联删除、其余默认限制。

---

## 提示词 2：认证与 JWT（注册、登录、退出黑名单）

**提示词原文**

```text
请用 Spring Boot 3.2.5 + Spring Security 6.2 + jjwt 0.12.5 + Redis 实现注册、登录、退出登录：
1. 注册：用户名 4-20 位字母数字、密码 8-32 位且同时包含字母和数字，用户名和邮箱唯一，密码用 BCryptPasswordEncoder 存储，新用户默认分配 USER 角色；
2. 登录：成功后生成 JWT，sub 为用户 ID，加入随机 jti，有效期 2 小时；用户不存在与密码错误返回同一个提示“用户名或密码错误”，HTTP 401；返回 token、expiresIn、用户信息（不含密码）、角色编码列表、权限编码列表；
3. 退出：把当前令牌的 jti 以 auth:blacklist:{jti} 写入 Redis，TTL 等于令牌剩余有效期；
4. 过滤器 JwtAuthenticationFilter 继承 OncePerRequestFilter，读取 Authorization: Bearer 令牌，校验签名与过期时间，检查 Redis 黑名单，然后根据用户 ID 从数据库重新加载用户与权限写入 SecurityContext；
5. 未认证返回 401 JSON，无权限返回 403 JSON；开启 @EnableMethodSecurity；关闭 session 与 csrf。
```

**对应文件**：`security/JwtTokenProvider.java`、`security/JwtAuthenticationFilter.java`、`security/LoginUser.java`、`service/impl/AuthServiceImpl.java`、`service/impl/LogoutServiceImpl.java`、`config/SecurityConfig.java`、`security/RestAuthenticationEntryPoint.java`、`security/RestAccessDeniedHandler.java`

**人工修改**：AI 初稿把过滤器加在 `UsernamePasswordAuthenticationFilter` 之后，改为 `addFilterBefore` 确保先认证；初稿没有处理令牌异常，改为过滤器内部捕获所有异常、解析失败时保持未认证状态，由入口点统一返回 401；补充 Redis 不可用时的失败关闭（fail-closed）处理；将 401/403 的响应体改为统一 `R` 结构并设置 `application/json;charset=UTF-8`；CORS 允许前端 `localhost:5173` 的跨域与 OPTIONS 预检；令牌密钥抽取到 `application.yml` 的 `jwt.secret`，不在代码中硬编码。

---

## 提示词 3：RBAC 权限管理

**提示词原文**

```text
请为系统设计基于 5 张表的 RBAC：sys_user、sys_role、sys_permission、sys_user_role、sys_role_permission，权限编码形如“模块:操作”（例如 reservation:approve），直接用作用户的 Spring Security authority。
要求：
1. 提供权限查询 Mapper：按用户 ID 查询启用角色的编码列表，以及该用户的权限编码集合（SQL 需要 JOIN 角色权限表、角色表、用户角色表，并且只统计 status=1 的角色）；
2. 每次请求由 UserDetailsServiceImpl 加载用户和权限，不做任何缓存，这样管理员修改角色权限后下一次请求立即生效；
3. 用户管理接口：分页查询（关键字、状态筛选）、新增用户并分配角色、修改用户资料与启用禁用、为用户分配角色，使用 @PreAuthorize("hasAuthority('user:list')") 等做接口鉴权；
4. 角色管理接口：查询角色列表及其权限 ID、新增角色、修改角色、为角色分配权限、查询全部权限；
5. 提供 GET /api/auth/me 返回当前用户信息、角色编码列表和权限编码列表；
6. 预约列表接口：没有 reservation:view:all 权限时，服务层强制把查询条件 user_id 设为当前用户 ID；详情、修改、取消、日志接口要用 getOwnedReservation 做数据归属校验，不是本人且没有 view:all 权限时返回 403。
```

**对应文件**：`mapper/SysPermissionMapper.java`、`backend/src/main/resources/mapper/SysPermissionMapper.xml`、`service/impl/UserDetailsServiceImpl.java`、`service/impl/SysUserServiceImpl.java`、`service/impl/SysRoleServiceImpl.java`、`controller/UserController.java`、`controller/RoleController.java`、`controller/PermissionController.java`、`service/impl/ReservationServiceImpl.java`

**人工修改**：AI 最初建议用 `@Cacheable` 缓存权限集合，人工移除缓存，改为每次请求实时查库，保证“修改权限后下一次请求即时生效”；补充内置管理员保护（`admin` 不能被禁用、必须保留 `SUPER_ADMIN` 角色、`SUPER_ADMIN` 角色不可停用或修改权限）；把“删除旧关联再插入新关联”放在 `@Transactional` 事务中；给 `UserVO` 增加 `roleIds`、`roleNames` 便于前端回显；将 `assignRoles`、`assignPermissions` 中的重复 ID 用 `LinkedHashSet` 去重防止联合主键冲突。

---

## 提示词 4：预约状态机与时间冲突检测

**提示词原文**

```text
请用 Spring Boot + MyBatis-Plus 实现预约业务的核心规则：
1. 预约状态枚举 ReservationStatus：PENDING、APPROVED、REJECTED、CANCELLED、COMPLETED；合法流转：PENDING -> APPROVED/REJECTED/CANCELLED，APPROVED -> COMPLETED/CANCELLED，其余终态不允许任何迁移；提供 canTransitTo 方法；
2. 统一的 transit 方法：用 selectByIdForUpdate 对预约行加锁，判断状态迁移是否合法，非法时抛出 BusinessException 返回 HTTP 409、业务码 40901；更新预约状态、审批人、审批意见，并向 reservation_status_log 插入一条日志；
3. 时间冲突检测 SQL：同一场地、状态为 PENDING 或 APPROVED、且 start_time < #{endTime} 且 end_time > #{startTime}，可以排除指定 ID；创建预约、修改预约、审批通过时都要检测，冲突返回 409、业务码 40902；
4. 创建预约和审批通过前，对 venue 记录执行 SELECT id FROM venue WHERE id = ? FOR UPDATE 加行锁，防止并发请求同时通过冲突检测；
5. 取消预约：待审批可以直接取消；已通过的只有当前时间早于 start_time 才允许取消；只有本人或有 reservation:view:all 权限的用户可以取消；
6. 分页查询用 LambdaQueryWrapper + 分页插件，状态、场地、日期范围、关键字（活动名称或预约单号）筛选，结果需要带场地名称、申请人姓名，用 XML 里的相关子查询实现。
```

**对应文件**：`enums/ReservationStatus.java`、`service/impl/ReservationServiceImpl.java`、`mapper/ReservationMapper.java`、`backend/src/main/resources/mapper/ReservationMapper.xml`、`dto/ReservationCreateDTO.java`、`dto/ReservationQuery.java`

**人工修改**：AI 初稿只在创建时检测冲突，人工在审批通过（`transit` 中 `target == APPROVED`）时增加二次冲突检测并加场地行锁；补充 `getOwnedReservation` 数据归属校验和 `page` 中强制 `userId`；补充“已通过且已开始不能取消”的业务约束（错误码 40905）；给 `ReservationCreateDTO` 增加 `@Future` 与 `@AssertTrue` 的时间合法性校验；XML 初稿用 `LEFT JOIN` 关联场地和用户表，改为在 `FROM reservation r` 上用相关子查询取展示字段，避免 `status`、`created_at` 等列名在 JOIN 后歧义、从而可以复用 `LambdaQueryWrapper`。

---

## 提示词 5：统一响应、全局异常处理与参数校验

**提示词原文**

```text
请为 Spring Boot 3 项目设计统一的接口返回格式与异常处理：
1. R<T> {code, message, data}，成功 code=200；分页结果 PageResult<T> {records, total, page, size, pages}；
2. ErrorCode 枚举包含业务码、HTTP 状态码和提示信息：40001 参数校验失败、40101 未认证、40102 账号禁用、40301 无权限、40401 不存在、40901 非法状态流转、40902 时间冲突、50001 服务器内部错误；
3. BusinessException 携带 ErrorCode；GlobalExceptionHandler 使用 @RestControllerAdvice 处理 BusinessException、BindException（@Valid 失败取第一个字段错误信息）、ConstraintViolationException、HttpMessageNotReadableException、AccessDeniedException（返回 403）、NoResourceFoundException（404）以及兜底 Exception（记录日志、返回 50001，不返回堆栈）；
4. 所有请求 DTO 使用 jakarta.validation 注解（@NotBlank、@Size、@Pattern、@Email、@NotNull、@Future、@AssertTrue 等），提示信息用中文。
```

**对应文件**：`common/R.java`、`common/PageResult.java`、`common/ErrorCode.java`、`common/BusinessException.java`、`common/GlobalExceptionHandler.java`、`dto/*.java`

**人工修改**：补充了不暴露堆栈的兜底处理；按任务书要求把“用户名或密码错误”“账号已被禁用”做成不同的业务码但统一从 `BusinessException` 抛出；为 `ReservationCreateDTO` 的 `isTimeRangeValid` 加 `@JsonIgnore` 避免被 Jackson 当成请求字段；调整 `LocalDateTime` 的全局序列化/反序列化格式为 `yyyy-MM-dd HH:mm:ss`（`config/JacksonConfig.java`）。

---

## 提示词 6：Vue 3 前端页面（演示用）

**提示词原文**

```text
请用 Vue 3（script setup）+ Vite + Element Plus + Pinia + Vue Router + Axios 写一个演示用的前端：
1. Axios 实例 baseURL 为 /api，请求拦截器从 localStorage 读取 token 加 Authorization: Bearer；响应拦截器 code===200 时直接返回 data，其他情况 ElMessage 提示 message，HTTP 401 时清除本地 token 并跳转 /login；
2. Pinia 用户 store：login 保存 token 与用户信息，fetchMe 调 /api/auth/me 刷新角色和 permissions，hasPerm/hasAny 判断权限，logout 调退出接口后清空状态；
3. 路由守卫：带 meta.public 的页面直接进入；其他页面未登录跳 /login；已登录但 permissions 为空时先调 fetchMe，再按 meta.perms 判断页面权限；
4. 自定义指令 v-perm，无权限时移除按钮；
5. 页面：登录/注册、场地浏览（分类/关键字/最小容量筛选 + 分页 + 预约弹窗）、我的预约（状态筛选、修改、取消、状态日志时间线）、预约审批（通过/驳回/完成/取消）、场地与分类管理、用户管理（新增、编辑、分配角色）、角色权限管理、统计概览。
```

**对应文件**：`frontend/src/utils/request.js`、`frontend/src/store/user.js`、`frontend/src/router/index.js`、`frontend/src/directives/perm.js`、`frontend/src/api/*.js`、`frontend/src/layout/MainLayout.vue`、`frontend/src/views/*.vue`

**人工修改**：AI 初稿在 `request.js` 里直接 import router 和 store 造成循环依赖，改为 401 时清理 localStorage 并用 `window.location.href = '/login'` 整页跳转；路由守卫改为“首次进入或刷新时调用 `/api/auth/me` 拉取最新权限”，这样管理员改了角色权限后刷新页面即可看到变化；为 `MyReservations`、`Approval` 的状态与操作按钮补充了 `PENDING/APPROVED` 等条件判断；`v-perm` 指令从“隐藏元素”改为“移除元素”，并注明真正的鉴权在后端。

---

## 总结

| 序号 | 应用环节 | 核心提示词（摘要） | 对应代码文件 | 人工修改要点 |
| --- | --- | --- | --- | --- |
| 1 | 数据库脚本 | 9 个实体的 schema.sql 与 data.sql | `db/schema.sql`、`db/data.sql` | 组合索引、BCrypt 哈希、权限矩阵核对 |
| 2 | 认证与 JWT | 注册/登录/退出黑名单、JWT 过滤器 | `security/*`、`AuthServiceImpl`、`LogoutServiceImpl`、`SecurityConfig` | 过滤器顺序、401/403 处理器、失败关闭 |
| 3 | RBAC 权限 | 5 表模型、权限查询、`@PreAuthorize`、数据归属 | `SysPermissionMapper.xml`、`*ServiceImpl`、`*Controller` | 去掉权限缓存、内置保护、事务 |
| 4 | 预约状态机 | 状态枚举、transit、冲突检测 SQL、行锁 | `ReservationStatus`、`ReservationServiceImpl`、`ReservationMapper.xml` | 审批二次检测、归属校验、取消限制 |
| 5 | 统一响应 | R、PageResult、ErrorCode、全局异常处理 | `common/*`、`dto/*` | 兜底处理、时间格式、校验注解 |
| 6 | 前端页面 | Vue 3 + Element Plus 演示页面 | `frontend/src/**` | 循环依赖、路由守卫刷新权限、按钮条件 |
