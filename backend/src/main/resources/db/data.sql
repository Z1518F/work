-- =============================================================
-- 校园场地预约管理系统 种子数据脚本（依赖 schema.sql 已执行）
-- 执行方式：mysql -u root -p < data.sql
-- 演示账号：admin / Admin@123（超级管理员）
--           manager / Manager@123（场地管理员）
--           user / User@123（普通用户）
-- =============================================================
USE campus_venue;

-- ---------------- 角色（3 个） ----------------
INSERT INTO sys_role (id, code, name, description, status) VALUES
    (1, 'SUPER_ADMIN', '超级管理员', '拥有系统全部权限，负责用户、角色与权限配置', 1),
    (2, 'VENUE_MANAGER', '场地管理员', '负责场地与分类维护、预约审批与完成、统计查看', 1),
    (3, 'USER', '普通用户', '浏览场地、提交预约、查看与取消本人预约', 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description), status = VALUES(status);

-- ---------------- 权限（20 项，接口/操作级别） ----------------
INSERT INTO sys_permission (id, code, name, module, description) VALUES
    (1,  'user:list',              '查询用户',     'user',           '分页查询用户'),
    (2,  'user:create',            '新增用户',     'user',           '新增用户并为其分配角色'),
    (3,  'user:update',            '修改用户',     'user',           '修改用户资料、启用或禁用账号'),
    (4,  'user:assign-role',       '分配角色',     'user',           '为用户分配角色'),
    (5,  'role:list',              '查询角色',     'role',           '查询角色与全部权限'),
    (6,  'role:manage',            '管理角色',     'role',           '新增、修改角色'),
    (7,  'role:assign-perm',       '分配权限',     'role',           '为角色分配权限'),
    (8,  'venue_category:list',    '查询场地分类', 'venue_category', '查询场地分类'),
    (9,  'venue_category:manage',  '管理场地分类', 'venue_category', '新增、修改、删除场地分类'),
    (10, 'venue:list',             '查询场地',     'venue',          '分页查询场地'),
    (11, 'venue:detail',           '查看场地详情', 'venue',          '查看场地详情'),
    (12, 'venue:manage',           '管理场地',     'venue',          '新增、修改、删除场地'),
    (13, 'reservation:create',     '提交预约',     'reservation',    '提交预约、修改本人待审批预约'),
    (14, 'reservation:list',       '查询预约',     'reservation',    '查询有权限范围内的预约列表与详情'),
    (15, 'reservation:view:all',   '查看全部预约', 'reservation',    '查看全部用户的预约'),
    (16, 'reservation:cancel',     '取消预约',     'reservation',    '取消预约'),
    (17, 'reservation:approve',    '审批通过',     'reservation',    '审批通过预约'),
    (18, 'reservation:reject',     '审批驳回',     'reservation',    '审批驳回预约'),
    (19, 'reservation:complete',   '完成预约',     'reservation',    '完成预约'),
    (20, 'stats:view',             '查看统计',     'stats',          '查看预约统计')
ON DUPLICATE KEY UPDATE name = VALUES(name), module = VALUES(module), description = VALUES(description);

-- ---------------- 角色-权限矩阵 ----------------
DELETE FROM sys_role_permission WHERE role_id IN (1, 2, 3);

-- 超级管理员：全部 20 项权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 场地管理员：13 项权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id FROM sys_permission WHERE code IN (
    'venue_category:list', 'venue_category:manage', 'venue:list', 'venue:detail', 'venue:manage',
    'reservation:create', 'reservation:list', 'reservation:view:all', 'reservation:cancel',
    'reservation:approve', 'reservation:reject', 'reservation:complete', 'stats:view');

-- 普通用户：6 项权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission WHERE code IN (
    'venue_category:list', 'venue:list', 'venue:detail',
    'reservation:create', 'reservation:list', 'reservation:cancel');

-- ---------------- 演示账号（密码均为 BCrypt 哈希） ----------------
INSERT INTO sys_user (id, username, password_hash, real_name, email, phone, status) VALUES
    (1, 'admin',   '$2a$10$vClX83sWxKUHm6AihH./0ORI7Y2Vp7VOKpTcJG7HNH.ymdeLx4ITi', '系统管理员', 'admin@campus.edu.cn',   '13800000001', 1),
    (2, 'manager', '$2a$10$rXybeVDCnONeDtqhuFJNxezkvXdyqtStgD/PLq31hO6pOwpdkMT3C', '李管理员',   'manager@campus.edu.cn', '13800000002', 1),
    (3, 'user',    '$2a$10$dU.kuuniaqAt2h1qZ.E2ue7P47kKISLtEffdaM247LoTj1mz8rFC2', '王同学',     'user@campus.edu.cn',    '13800000003', 1)
ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash), real_name = VALUES(real_name),
                        email = VALUES(email), phone = VALUES(phone), status = VALUES(status);

DELETE FROM sys_user_role WHERE user_id IN (1, 2, 3);
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2), (3, 3);

-- ---------------- 场地分类（3 个） ----------------
INSERT INTO venue_category (id, name, code, sort) VALUES
    (1, '教室',     'classroom',    1),
    (2, '报告厅',   'lecture_hall', 2),
    (3, '体育场馆', 'sports',       3)
ON DUPLICATE KEY UPDATE name = VALUES(name), code = VALUES(code), sort = VALUES(sort);

-- ---------------- 示例场地（6 个） ----------------
INSERT INTO venue (id, category_id, name, code, capacity, location, description, status) VALUES
    (1, 1, 'A-101 多媒体教室',   'JX-A101',  60, '教学楼 A 座 1 层', '配备投影仪、音响与 60 个座位，适合班会与小班教学', 1),
    (2, 1, 'A-203 智慧教室',     'JX-A203',  45, '教学楼 A 座 2 层', '配备智慧黑板与录播设备，适合研讨型课程',           1),
    (3, 2, '学术报告厅',         'BG-AH01', 200, '行政楼 1 层',      '配备舞台、灯光与扩声系统，适合讲座与大型活动',     1),
    (4, 2, '图书信息楼报告厅',   'BG-TS01', 150, '图书信息楼 1 层',  '配备投影与无线话筒，适合学术报告',                 1),
    (5, 3, '体育馆羽毛球场',     'TY-YM01',  40, '体育馆 1 层东区',  '6 片标准羽毛球场地，需自备球拍',                   1),
    (6, 3, '体育馆篮球场',       'TY-LQ01', 100, '体育馆 1 层西区',  '1 片标准篮球场，可承办班级联赛',                   1)
ON DUPLICATE KEY UPDATE name = VALUES(name), category_id = VALUES(category_id), capacity = VALUES(capacity),
                        location = VALUES(location), description = VALUES(description), status = VALUES(status);
