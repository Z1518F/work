-- =============================================================
-- 校园场地预约管理系统 建库脚本（MySQL 8.0，InnoDB，utf8mb4）
-- 执行方式：mysql -u root -p < schema.sql
-- 说明：先删除后创建，重复执行会清空全部数据。
-- =============================================================
CREATE DATABASE IF NOT EXISTS campus_venue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_venue;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS reservation_status_log;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS venue;
DROP TABLE IF EXISTS venue_category;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户表
CREATE TABLE sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username      VARCHAR(32)  NOT NULL COMMENT '登录用户名',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    real_name     VARCHAR(32)  DEFAULT NULL COMMENT '真实姓名',
    email         VARCHAR(64)  DEFAULT NULL COMMENT '电子邮箱',
    phone         VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 禁用',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    UNIQUE KEY uk_sys_user_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 2. 角色表
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    code        VARCHAR(32)  NOT NULL COMMENT '角色编码',
    name        VARCHAR(32)  NOT NULL COMMENT '角色名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

-- 3. 权限表（权限编码细化到接口/操作级别，如 reservation:approve）
CREATE TABLE sys_permission (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    code        VARCHAR(64)  NOT NULL COMMENT '权限编码：模块:操作',
    name        VARCHAR(64)  NOT NULL COMMENT '权限名称',
    module      VARCHAR(32)  NOT NULL COMMENT '所属模块',
    description VARCHAR(255) DEFAULT NULL COMMENT '权限说明',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_permission_code (code),
    KEY idx_sys_permission_module (module)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '权限表';

-- 4. 用户-角色关联表（多对多）
CREATE TABLE sys_user_role (
    user_id    BIGINT   NOT NULL COMMENT '用户ID',
    role_id    BIGINT   NOT NULL COMMENT '角色ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (user_id, role_id),
    KEY idx_sys_user_role_role (role_id),
    CONSTRAINT fk_sys_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_sys_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户角色关联表';

-- 5. 角色-权限关联表（多对多）
CREATE TABLE sys_role_permission (
    role_id       BIGINT   NOT NULL COMMENT '角色ID',
    permission_id BIGINT   NOT NULL COMMENT '权限ID',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (role_id, permission_id),
    KEY idx_sys_role_permission_perm (permission_id),
    CONSTRAINT fk_sys_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE,
    CONSTRAINT fk_sys_role_permission_perm FOREIGN KEY (permission_id) REFERENCES sys_permission (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色权限关联表';

-- 6. 场地分类表
CREATE TABLE venue_category (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name       VARCHAR(32) NOT NULL COMMENT '分类名称',
    code       VARCHAR(32) NOT NULL COMMENT '分类编码',
    sort       INT         NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_venue_category_name (name),
    UNIQUE KEY uk_venue_category_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '场地分类表';

-- 7. 场地表（多个场地属于一个分类：venue_category 1 : N venue）
CREATE TABLE venue (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '场地ID',
    category_id BIGINT       NOT NULL COMMENT '所属分类ID',
    name        VARCHAR(64)  NOT NULL COMMENT '场地名称',
    code        VARCHAR(32)  NOT NULL COMMENT '场地编号',
    capacity    INT          NOT NULL COMMENT '可容纳人数',
    location    VARCHAR(128) NOT NULL COMMENT '所在楼栋与房间',
    description VARCHAR(500) DEFAULT NULL COMMENT '设施与使用说明',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 可预约，0 停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_venue_code (code),
    KEY idx_venue_category (category_id),
    KEY idx_venue_status (status),
    CONSTRAINT fk_venue_category FOREIGN KEY (category_id) REFERENCES venue_category (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '场地表';

-- 8. 预约表（用户 1 : N 预约，场地 1 : N 预约）
CREATE TABLE reservation (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    reservation_no VARCHAR(32)  NOT NULL COMMENT '预约单号',
    venue_id       BIGINT       NOT NULL COMMENT '预约场地ID',
    user_id        BIGINT       NOT NULL COMMENT '申请人ID',
    title          VARCHAR(100) NOT NULL COMMENT '活动名称',
    purpose        VARCHAR(500) DEFAULT NULL COMMENT '活动说明',
    start_time     DATETIME     NOT NULL COMMENT '开始时间',
    end_time       DATETIME     NOT NULL COMMENT '结束时间',
    status         VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED/CANCELLED/COMPLETED',
    reviewer_id    BIGINT       DEFAULT NULL COMMENT '审批人ID',
    review_remark  VARCHAR(255) DEFAULT NULL COMMENT '审批意见或取消原因',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_reservation_no (reservation_no),
    KEY idx_reservation_venue_status_time (venue_id, status, start_time, end_time),
    KEY idx_reservation_user (user_id),
    KEY idx_reservation_status (status),
    KEY idx_reservation_reviewer (reviewer_id),
    CONSTRAINT fk_reservation_venue FOREIGN KEY (venue_id) REFERENCES venue (id),
    CONSTRAINT fk_reservation_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_reservation_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '预约表';

-- 9. 预约状态流转日志表（预约 1 : N 状态日志）
CREATE TABLE reservation_status_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    reservation_id BIGINT       NOT NULL COMMENT '预约ID',
    operator_id    BIGINT       DEFAULT NULL COMMENT '操作人ID',
    from_status    VARCHAR(16)  DEFAULT NULL COMMENT '原状态，提交申请时为空',
    to_status      VARCHAR(16)  NOT NULL COMMENT '目标状态',
    remark         VARCHAR(255) DEFAULT NULL COMMENT '备注',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_status_log_reservation (reservation_id),
    KEY idx_status_log_operator (operator_id),
    CONSTRAINT fk_status_log_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id) ON DELETE CASCADE,
    CONSTRAINT fk_status_log_operator FOREIGN KEY (operator_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '预约状态流转日志表';
