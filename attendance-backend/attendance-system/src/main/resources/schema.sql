-- =============================================
-- 企业员工人事考勤管理平台 —— 建表脚本（重构版）
-- MySQL 8.x / InnoDB / utf8mb4
-- 说明：
--   1. RBAC 权限：sys_role / sys_permission / sys_role_permission / sys_user_role
--   2. 核心业务：attendance_rule（规则）/ shift_schedule（排班）
--              clock_in_record（打卡流水）/ attendance_apply（异常申请）
--              attendance_daily（每日汇总，定时任务落点）
--   3. 原 attendance_record、leave_request 已废弃删除
-- =============================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========== 基础：部门 / 员工 / 用户 ==========
CREATE TABLE IF NOT EXISTS `department` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `name`       VARCHAR(50) NOT NULL COMMENT '部门名称',
    `manager_id` BIGINT      DEFAULT NULL COMMENT '主管员工ID',
    `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`),
    KEY `idx_manager_id` (`manager_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '部门表';

CREATE TABLE IF NOT EXISTS `employee` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '员工ID',
    `user_id`       BIGINT      DEFAULT NULL COMMENT '关联用户表ID',
    `name`          VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender`        TINYINT     DEFAULT 0 COMMENT '0未知 1男 2女',
    `phone`         VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email`         VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    `face_photo`    MEDIUMTEXT  DEFAULT NULL COMMENT '人脸底图(base64)',
    `department_id` BIGINT      DEFAULT NULL COMMENT '所属部门ID',
    `position`      VARCHAR(50) DEFAULT NULL COMMENT '职位',
    `hire_date`     DATE        DEFAULT NULL COMMENT '入职日期',
    `created_at`    DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_department_id` (`department_id`),
    CONSTRAINT `fk_employee_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '员工信息表';

CREATE TABLE IF NOT EXISTS `user` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`   VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password`   VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 加密）',
    `status`     TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户登录账号表（角色见 sys_user_role）';

-- ========== RBAC 权限模型 ==========
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `code`        VARCHAR(50)  NOT NULL COMMENT '角色编码 ROLE_*',
    `name`        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id`   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `code` VARCHAR(50) NOT NULL COMMENT '权限码，如 attendance:check',
    `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '权限表';

CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `role_id`       BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`),
    KEY `idx_perm_id` (`permission_id`),
    CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`),
    CONSTRAINT `fk_rp_perm` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色-权限映射表';

CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`),
    CONSTRAINT `fk_ur_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_ur_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户-角色映射表';

-- ========== 考勤规则 ==========
CREATE TABLE IF NOT EXISTS `attendance_rule` (
    `id`                   BIGINT        NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    `name`                 VARCHAR(50)   NOT NULL COMMENT '规则名称',
    `check_in_time`        TIME          NOT NULL COMMENT '上班时间',
    `check_out_time`       TIME          NOT NULL COMMENT '下班时间',
    `late_grace_minutes`   INT           NOT NULL DEFAULT 0 COMMENT '迟到宽限分钟数',
    `early_leave_minutes`  INT           NOT NULL DEFAULT 0 COMMENT '早退宽限分钟数',
    `overtime_factor`      DECIMAL(3,2)  NOT NULL DEFAULT 1.50 COMMENT '加班工资系数',
    `absent_minutes`       INT           NOT NULL DEFAULT 0 COMMENT '旷工判定：迟到超过N分钟即旷工',
    `enabled`              TINYINT       NOT NULL DEFAULT 1 COMMENT '是否启用 1启用 0停用',
    `created_at`           DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`           DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '考勤规则表';

-- ========== 排班 ==========
CREATE TABLE IF NOT EXISTS `shift_schedule` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '排班ID',
    `employee_id` BIGINT      NOT NULL COMMENT '员工ID',
    `work_date`   DATE        NOT NULL COMMENT '排班日期',
    `shift_name`  VARCHAR(20) NOT NULL DEFAULT '早班' COMMENT '班次：早班/晚班/休息',
    `start_time`  TIME        DEFAULT NULL COMMENT '班次开始时间',
    `end_time`    TIME        DEFAULT NULL COMMENT '班次结束时间',
    `created_at`  DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_emp_date` (`employee_id`, `work_date`),
    CONSTRAINT `fk_shift_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '排班表';

-- ========== 打卡流水 ==========
CREATE TABLE IF NOT EXISTS `clock_in_record` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '打卡ID',
    `employee_id`   BIGINT       NOT NULL COMMENT '员工ID',
    `work_date`     DATE         NOT NULL COMMENT '归属工作日',
    `clock_time`    DATETIME     NOT NULL COMMENT '打卡时间',
    `clock_type`    VARCHAR(10)  NOT NULL COMMENT '打卡类型：CHECK_IN/CHECK_OUT',
    `source`        VARCHAR(20)  NOT NULL DEFAULT 'MANUAL' COMMENT '来源：FACE/FINGERPRINT/MANUAL',
    `location`      VARCHAR(255) DEFAULT NULL COMMENT '打卡位置',
    `photo`         MEDIUMTEXT   DEFAULT NULL COMMENT '打卡照片(base64)',
    `verify_status` VARCHAR(20)  DEFAULT NULL COMMENT '即时校验：NORMAL/LATE/EARLY',
    `created_at`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_emp_date_type` (`employee_id`, `work_date`, `clock_type`),
    KEY `idx_work_date` (`work_date`),
    CONSTRAINT `fk_clock_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '打卡流水表';

-- ========== 异常申请（请假/补卡/加班/调休） ==========
CREATE TABLE IF NOT EXISTS `attendance_apply` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `employee_id`     BIGINT       NOT NULL COMMENT '申请人ID',
    `apply_type`      VARCHAR(20)  NOT NULL COMMENT '类型：LEAVE/MAKEUP/OVERTIME/COMP_TIME',
    `start_time`      DATETIME     DEFAULT NULL COMMENT '开始时间',
    `end_time`        DATETIME     DEFAULT NULL COMMENT '结束时间',
    `reason`          VARCHAR(500) DEFAULT NULL COMMENT '事由',
    `status`          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
    `approver_id`     BIGINT       DEFAULT NULL COMMENT '审批人（员工ID）',
    `approve_time`    DATETIME     DEFAULT NULL COMMENT '审批时间',
    `approve_comment` VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
    `workflow_id`     VARCHAR(50)  DEFAULT NULL COMMENT '预留：工作流实例ID',
    `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_employee_id` (`employee_id`),
    KEY `idx_approver_id` (`approver_id`),
    KEY `idx_status_type` (`status`, `apply_type`),
    CONSTRAINT `fk_apply_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`),
    CONSTRAINT `fk_apply_approver` FOREIGN KEY (`approver_id`) REFERENCES `employee` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '考勤异常申请表';

-- ========== 每日汇总（定时任务计算） ==========
CREATE TABLE IF NOT EXISTS `attendance_daily` (
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '汇总ID',
    `employee_id`  BIGINT      NOT NULL COMMENT '员工ID',
    `work_date`    DATE        NOT NULL COMMENT '考勤日期',
    `status`       VARCHAR(20) NOT NULL COMMENT '出勤/迟到/早退/旷工/缺卡',
    `check_in_id`  BIGINT      DEFAULT NULL COMMENT '上班打卡ID',
    `check_out_id` BIGINT      DEFAULT NULL COMMENT '下班打卡ID',
    `computed_at`  DATETIME    DEFAULT NULL COMMENT '计算时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_emp_date` (`employee_id`, `work_date`),
    KEY `idx_work_date` (`work_date`),
    CONSTRAINT `fk_daily_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '每日考勤汇总表';

-- ========== 数据字典 ==========
CREATE TABLE IF NOT EXISTS `sys_dict_type` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
    `code`       VARCHAR(50)  NOT NULL COMMENT '类型编码',
    `name`       VARCHAR(50)  NOT NULL COMMENT '类型名称',
    `remark`     VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据字典类型表';

CREATE TABLE IF NOT EXISTS `sys_dict_item` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '字典项ID',
    `type_id`    BIGINT      NOT NULL COMMENT '字典类型ID',
    `label`      VARCHAR(50) NOT NULL COMMENT '显示标签',
    `value`      VARCHAR(50) NOT NULL COMMENT '值',
    `sort`       INT         NOT NULL DEFAULT 0 COMMENT '排序',
    `enabled`    TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_type_id` (`type_id`),
    CONSTRAINT `fk_dict_item_type` FOREIGN KEY (`type_id`) REFERENCES `sys_dict_type` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据字典项表';

-- ========== 公司信息 ==========
CREATE TABLE IF NOT EXISTS `company_info` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        VARCHAR(100) NOT NULL COMMENT '公司名称',
    `short_name`  VARCHAR(50)  DEFAULT NULL COMMENT '简称',
    `address`     VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `email`       VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '简介',
    `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '公司信息表';

-- ========== 薪资记录 ==========
CREATE TABLE IF NOT EXISTS `salary_record` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '薪资ID',
    `employee_id` BIGINT        NOT NULL COMMENT '员工ID',
    `month`       VARCHAR(7)    NOT NULL COMMENT '考勤月份 yyyy-MM',
    `deduction`   DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '考勤扣款',
    `remark`      VARCHAR(255)  DEFAULT NULL COMMENT '扣款原因',
    `created_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_emp_month` (`employee_id`, `month`),
    CONSTRAINT `fk_salary_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '考勤扣款表';

-- ========== 操作日志 ==========
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id`         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id`    BIGINT        DEFAULT NULL COMMENT '操作人ID',
    `username`   VARCHAR(50)   DEFAULT NULL COMMENT '操作人账号',
    `module`     VARCHAR(50)   DEFAULT NULL COMMENT '操作模块',
    `operation`  VARCHAR(100)  DEFAULT NULL COMMENT '操作描述',
    `method`     VARCHAR(200)  DEFAULT NULL COMMENT '请求方法',
    `params`     VARCHAR(2000) DEFAULT NULL COMMENT '请求参数',
    `ip`         VARCHAR(50)   DEFAULT NULL COMMENT '来源IP',
    `status`     TINYINT       NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
    `error_msg`  VARCHAR(1000) DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';

SET FOREIGN_KEY_CHECKS = 1;
