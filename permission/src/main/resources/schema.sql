-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS saas_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE saas_db;

-- ============================================================
-- 用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '密码（BCrypt 加密）',
    `real_name`   VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `role`        VARCHAR(32)  NOT NULL DEFAULT 'user' COMMENT '角色: admin / user',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1=正常, 0=禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 角色表
-- ============================================================
CREATE TABLE IF NOT EXISTS `role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_code`   VARCHAR(64)  NOT NULL COMMENT '角色编码（唯一）',
    `role_name`   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 菜单/权限表
-- ============================================================
CREATE TABLE IF NOT EXISTS `menu` (
    `id`        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id` BIGINT       NOT NULL DEFAULT 0 COMMENT '父菜单ID（0=顶级）',
    `menu_name` VARCHAR(64)  NOT NULL COMMENT '菜单名称',
    `path`      VARCHAR(128) DEFAULT NULL COMMENT '路由路径',
    `component` VARCHAR(128) DEFAULT NULL COMMENT '前端组件路径',
    `perms`     VARCHAR(128) DEFAULT NULL COMMENT '权限标识（如 user:add）',
    `type`      CHAR(1)      NOT NULL DEFAULT 'M' COMMENT '类型: M=目录, C=菜单, B=按钮',
    `icon`      VARCHAR(64)  DEFAULT NULL COMMENT '图标',
    `sort_order` INT         NOT NULL DEFAULT 0 COMMENT '排序',
    `status`    TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    `create_time` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================================
-- 用户-角色 关系表（多对多）
-- ============================================================
CREATE TABLE IF NOT EXISTS `user_role` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关系表';

-- ============================================================
-- 角色-菜单 关系表（多对多）
-- ============================================================
CREATE TABLE IF NOT EXISTS `role_menu` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关系表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 默认角色
INSERT IGNORE INTO `role` (`id`, `role_code`, `role_name`, `description`) VALUES
(1, 'admin',  '管理员', '系统管理员，拥有全部权限'),
(2, 'user',   '普通用户', '普通用户权限');

-- 默认菜单
INSERT IGNORE INTO `menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `perms`, `type`, `icon`, `sort_order`) VALUES
-- 一级目录
(1,  0, '系统管理', '/sys',         NULL,            NULL,           'M', 'setting',    1),
-- 二级菜单
(2,  1, '用户管理', '/sys/user',    'user/UserList', 'user:list',    'C', 'user',       1),
(3,  1, '角色管理', '/sys/role',    'role/RoleList', 'role:list',    'C', 'team',       2),
(4,  1, '菜单管理', '/sys/menu',    'menu/MenuList', 'menu:list',    'C', 'menu',       3),
-- 按钮权限（用户管理）
(5,  2, '新增用户', NULL,           NULL,            'user:add',     'B', NULL,         1),
(6,  2, '编辑用户', NULL,           NULL,            'user:edit',    'B', NULL,         2),
(7,  2, '删除用户', NULL,           NULL,            'user:delete',  'B', NULL,         3),
-- 按钮权限（角色管理）
(8,  3, '新增角色', NULL,           NULL,            'role:add',     'B', NULL,         1),
(9,  3, '编辑角色', NULL,           NULL,            'role:edit',    'B', NULL,         2),
(10, 3, '删除角色', NULL,           NULL,            'role:delete',  'B', NULL,         3),
(11, 3, '分配权限', NULL,           NULL,            'role:perm',    'B', NULL,         4),
-- 按钮权限（菜单管理）
(12, 4, '新增菜单', NULL,           NULL,            'menu:add',     'B', NULL,         1),
(13, 4, '编辑菜单', NULL,           NULL,            'menu:edit',    'B', NULL,         2),
(14, 4, '删除菜单', NULL,           NULL,            'menu:delete',  'B', NULL,         3);

-- 给 admin 角色分配所有菜单
INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `menu`;

-- 给 user 角色分配基本菜单（只能看到系统管理目录 + 用户管理）
INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (2, 2);

-- 补充：操作日志菜单
INSERT IGNORE INTO `menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `perms`, `type`, `icon`, `sort_order`) VALUES
(15, 1, '操作日志', '/sys/log', 'operlog/OperLog', 'log:list', 'C', 'file-text', 4);

INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES (1, 15);

-- ============================================================
-- 操作日志表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_oper_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT       DEFAULT NULL COMMENT '用户ID',
    `username`    VARCHAR(64)  DEFAULT NULL COMMENT '操作用户名',
    `module`      VARCHAR(64)  DEFAULT NULL COMMENT '模块名',
    `operation`   VARCHAR(64)  DEFAULT NULL COMMENT '操作类型',
    `method`      VARCHAR(255) DEFAULT NULL COMMENT '请求方法',
    `params`      TEXT         DEFAULT NULL COMMENT '请求参数',
    `time_cost`   BIGINT       DEFAULT NULL COMMENT '耗时（毫秒）',
    `ip`          VARCHAR(64)  DEFAULT NULL COMMENT '操作IP',
    `status`      VARCHAR(10)  DEFAULT NULL COMMENT '状态: SUCCESS / FAIL',
    `error_msg`   TEXT         DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_module` (`module`),
    KEY `idx_operation` (`operation`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 票种表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ticket` (
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `ticket_name`     VARCHAR(128)   NOT NULL COMMENT '票种名称',
    `description`     VARCHAR(512)   DEFAULT NULL COMMENT '描述',
    `price`           DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '价格',
    `total_stock`     INT            NOT NULL DEFAULT 0 COMMENT '总库存',
    `remaining_stock` INT            NOT NULL DEFAULT 0 COMMENT '剩余库存',
    `start_time`      DATETIME       DEFAULT NULL COMMENT '售卖开始时间',
    `end_time`        DATETIME       DEFAULT NULL COMMENT '售卖结束时间',
    `status`          TINYINT        NOT NULL DEFAULT 1 COMMENT '状态: 1=上架, 0=下架',
    `version`         INT            NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票种表';

-- 票务管理菜单
INSERT IGNORE INTO `menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `perms`, `type`, `icon`, `sort_order`) VALUES
(20, 0, '票务系统', '/ticket',      NULL,                 NULL,           'M', 'shop',       2),
(21,20, '票务管理', '/ticket/manage','ticket/TicketList',  'ticket:list',  'C', 'ticket',     1);

INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES (1, 20), (1, 21);

-- 票务商城菜单（普通用户可见）
INSERT IGNORE INTO `menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `perms`, `type`, `icon`, `sort_order`) VALUES
(22,20, '票务商城', '/ticket/shop',   'ticket/TicketShop', NULL,           'C', 'shopping',   2);

INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES (1, 22), (2, 20), (2, 22);

-- 订单管理菜单（仅管理员可见）
INSERT IGNORE INTO `menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `perms`, `type`, `icon`, `sort_order`) VALUES
(23,20, '订单管理', '/ticket/order',   'order/OrderList',  'order:list',   'C', 'file-done',  3);

INSERT IGNORE INTO `role_menu` (`role_id`, `menu_id`) VALUES (1, 23);

-- ============================================================
-- 订单表
-- ============================================================
CREATE TABLE IF NOT EXISTS `purchase_order` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `ticket_id`   BIGINT       NOT NULL COMMENT '票种ID',
    `ticket_name` VARCHAR(128) NOT NULL COMMENT '票种名称',
    `price`       DECIMAL(10,2) NOT NULL COMMENT '价格',
    `status`      VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS' COMMENT '状态: SUCCESS/FAIL',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_ticket_id` (`ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 测试数据
-- ============================================================

-- 3 个测试票种（供测试抢票用）
INSERT IGNORE INTO `ticket` (`id`, `ticket_name`, `description`, `price`, `total_stock`, `remaining_stock`, `start_time`, `end_time`, `status`) VALUES
(1, '周杰伦演唱会VIP票',   'VIP区前5排，含签名海报',   1880.00, 10, 10, '2025-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(2, '周杰伦演唱会普通票',   '看台区随机座位',           580.00,  50, 50, '2025-01-01 00:00:00', '2027-12-31 23:59:59', 1),
(3, '音乐节早鸟票',         '限时优惠，先到先得',       280.00,  20, 20, '2025-01-01 00:00:00', '2027-12-31 23:59:59', 1);
