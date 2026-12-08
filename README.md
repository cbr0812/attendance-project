# 企业员工人事考勤管理平台

前后端分离的考勤管理系统:员工信息管理、考勤打卡(位置 + 人脸)、请假/补卡/加班/调休审批、考勤规则配置、排班管理、考勤统计报表(部门出勤率)、账号与角色管理。

基于 **RBAC 用户-角色-权限** 模型,用 **Spring Security** 做方法级鉴权,内置每日凌晨的考勤日结定时任务(自动标记旷工)。

## 技术栈

| 端 | 技术 |
|----|------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts |
| 后端 | Spring Boot 4 + Spring Security + MyBatis-Plus + MySQL 8 + JWT |
| 认证 | JWT(无状态)+ BCrypt 密码加密 + Spring Security `@PreAuthorize` 方法级鉴权 |
| 人脸识别 | 百度智能云「人脸对比」v3(1:1 比对) |
| 定时任务 | Spring `@Scheduled` 考勤日结(比对排班自动标旷工) |

## 目录结构

```
attendance-project/
├── attendance-backend/          # 后端
│   └── attendance-system/
│       ├── pom.xml
│       └── src/main/
│           ├── java/com/attendance/attendance_system/
│           │   ├── controller/  # 接口层(含 @PreAuthorize 权限注解)
│           │   ├── service/     # 业务层(+ AttendanceCalculator 考勤计算器)
│           │   ├── mapper/      # 持久层(+ StatisticsMapper 报表分组 SQL)
│           │   ├── entity/      # 实体
│           │   ├── dto/ vo/     # 传输/视图对象
│           │   ├── config/      # SecurityConfig / DataInitializer 等
│           │   ├── security/    # JWT 过滤器 / PermissionRegistry / UserContext
│           │   └── task/        # AttendanceScheduler 考勤日结定时任务
│           └── resources/
│               ├── application.yml
│               ├── schema.sql    # 建表脚本
│               └── seed-data.sql # 20 人演示数据
├── attendance-frontend/         # 前端
│   ├── src/api/      # axios 封装 + 接口
│   ├── src/stores/   # Pinia(含 roles/permissions)
│   ├── src/router/   # 路由 + 权限守卫
│   ├── src/directives/ # v-perm 权限指令
│   ├── src/layout/   # 主布局(菜单按权限显隐)
│   └── src/views/    # 页面
└── docs/                        # 需求/设计/测试文档(暂为旧版三角色描述)
```

## 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 22+(或 24+)
- MySQL 8.x(本机已运行,默认 `root/root`)

## 启动步骤

### 1. 配置数据库与密钥

编辑 `attendance-backend/attendance-system/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/attendance_system?...
    username: root
    password: root          # ← 改成你的 MySQL 密码

baidu:
  face:
    api-key: "..."          # ← 百度云 API Key
    secret-key: "..."       # ← 百度云 Secret Key
    threshold: 80.0         # 人脸比对阈值
```

### 2. 建库建表 + 灌入演示数据

```bash
MYSQL="/c/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe"  # Windows 下 mysql 客户端路径

# 建库(如已存在可跳过;首次建议重建保证结构一致)
"$MYSQL" -uroot -proot -e "CREATE DATABASE IF NOT EXISTS attendance_system DEFAULT CHARACTER SET utf8mb4;"

# 建表
"$MYSQL" -uroot -proot --default-character-set=utf8mb4 attendance_system < attendance-backend/attendance-system/src/main/resources/schema.sql

# 灌入 20 人演示数据(角色/权限/部门/员工/排班/打卡/申请)
"$MYSQL" -uroot -proot --default-character-set=utf8mb4 attendance_system < attendance-backend/attendance-system/src/main/resources/seed-data.sql
```

> `seed-data.sql` 可重复执行(先清空业务表再重建)。若旧库结构与新表不一致,请先 `DROP DATABASE` 再重建。

### 3. 启动后端(端口 8080)

```bash
cd attendance-backend/attendance-system
mvn spring-boot:run
```

启动时 `DataInitializer` 会幂等初始化 4 个角色 + 25 个权限 + 映射,并创建内置账号 `admin/admin123`(ROLE_ADMIN)、`manager/manager123`(ROLE_DEPT_MANAGER)。

### 4. 启动前端(端口 5173)

```bash
cd attendance-frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173。前端已配置代理,把 `/api` 转发到 `http://localhost:8080`。

## 角色与权限矩阵

系统采用「用户-角色-权限」模型,4 个核心角色,每个角色对应一组权限码(存于 `sys_role_permission`)。

| 权限码 | 员工 | 部门主管 | 人事(HR) | 管理员 |
|--------|:--:|:--:|:--:|:--:|
| `attendance:check` 打卡 | ✅ | ✅ | ✅ | — |
| `attendance:view:own` 本人考勤 | ✅ | ✅ | ✅ | ✅ |
| `attendance:apply` 补卡/加班申请 | ✅ | ✅ | ✅ | — |
| `leave:apply` 请假申请 | ✅ | ✅ | ✅ | — |
| `leave:view:own` 本人申请 | ✅ | ✅ | ✅ | ✅ |
| `employee:view:own` / `employee:update:own` 本人信息 | ✅ | ✅ | ✅ | ✅ |
| `leave:approve` 审批本部门请假 | — | ✅ | ✅ | — |
| `attendance:view:dept` 本部门考勤 | — | ✅ | ✅ | ✅ |
| `employee:view:dept` 本部门员工 | — | ✅ | ✅ | ✅ |
| `attendance:exception:manage` 异常审批(补卡/加班/调休) | — | — | ✅ | — |
| `employee:manage` 员工管理 | — | — | ✅ | ✅ |
| `department:manage` 部门管理 | — | — | ✅ | ✅ |
| `attendance:rule:manage` 考勤规则配置 | — | — | ✅ | — |
| `shift:manage` 排班管理 | — | — | ✅ | — |
| `attendance:view:all` 全员考勤 | — | — | ✅ | ✅ |
| `report:export` 导出报表 | — | — | ✅ | — |
| `user:manage` 账号管理/重置密码 | — | — | — | ✅ |
| `role:assign` 角色分配 | — | — | — | ✅ |
| `dict:manage` 数据字典管理 | — | — | — | ✅ |
| `dict:view` 数据字典查看 | — | — | ✅ | ✅ |
| `company:manage` 公司信息配置 | — | — | — | ✅ |
| `salary:view:own` 查看个人薪资 | ✅ | ✅ | ✅ | ✅ |
| `salary:manage` 薪资管理 | — | — | ✅ | ✅ |
| `system:log` 日志查看 | — | — | — | ✅ |

> 管理员「不参与业务」(不打卡/不请假),只做账号/角色/字典/公司/日志管理与全局只读。审批的「本部门范围」是业务规则(靠 `department.manager_id` 推导),不是权限码。

## 核心数据模型

| 表 | 说明 |
|----|------|
| `department` / `employee` / `user` | 部门 / 员工 / 登录账号 |
| `sys_role` / `sys_permission` | 角色 / 权限 |
| `sys_role_permission` / `sys_user_role` | 角色-权限映射 / 用户-角色映射 |
| `attendance_rule` | 考勤规则(上下班时间、迟到/早退宽限、加班系数、旷工判定) |
| `shift_schedule` | 排班表 |
| `clock_in_record` | 打卡流水(一次一卡,`UNIQUE(employee_id, work_date, clock_type)` 防重) |
| `attendance_apply` | 异常申请(请假/补卡/加班/调休,`workflow_id` 预留工作流) |
| `attendance_daily` | 每日考勤汇总(定时任务计算写入) |
| `sys_dict_type` / `sys_dict_item` | 数据字典(假期类型/打卡来源等枚举) |
| `company_info` | 公司信息(单行配置) |
| `salary_record` | 薪资记录(工资条) |
| `sys_operation_log` | 操作日志(切面自动记录) |

## 主要接口

统一响应结构 `{ code, message, data }`,`code=200` 成功;受保护接口需 `Authorization: Bearer <token>`;鉴权用 `@PreAuthorize` 权限码。

| 模块 | 接口 |
|------|------|
| 认证 | `POST /api/auth/login`、`POST /api/auth/register` |
| 部门 | `POST /api/department`、`GET /api/department/list`、`PUT/DELETE /api/department/{id}` |
| 员工 | `GET/PUT /api/employee/me`、`POST /api/employee/me/face`、`GET /api/employee/list`、`POST/PUT/DELETE /api/employee[/{id}]` |
| 打卡 | `POST /api/attendance/check`、`GET /api/attendance/my-records`、`/summary`、`/all`、`/dept` |
| 申请 | `POST /api/apply`、`GET /api/apply/my`、`/pending`、`PUT /api/apply/approve/{id}` |
| 规则 | `GET /api/rule`、`PUT /api/rule` |
| 排班 | `GET /api/shift/list`、`POST /api/shift`、`DELETE /api/shift/{id}` |
| 报表 | `GET /api/report/dept-rate`、`GET /api/report/export`(CSV) |
| 系统 | `GET /api/user/list`、`PUT /api/user/{id}/password`、`/status`、`/roles` |
| 数据字典 | `GET /api/dict/items/{code}`、`/types`、`POST/PUT/DELETE /api/dict/type[/{id}]`、`POST/PUT/DELETE /api/dict/item[/{id}]` |
| 公司信息 | `GET /api/company`、`PUT /api/company` |
| 薪资 | `GET /api/salary/my`、`/list`、`POST /api/salary`、`DELETE /api/salary/{id}` |
| 日志 | `GET /api/log/list`、`DELETE /api/log/clear` |
| 任务 | `POST /api/task/recompute`(手动触发考勤日结) |

## 测试账号

| 账号 | 密码 | 角色 | 说明 |
|------|------|------|------|
| admin | admin123 | ROLE_ADMIN | 系统内置管理员(无员工档案) |
| manager | manager123 | ROLE_DEPT_MANAGER | 系统内置主管(无员工档案) |
| wangjianguo | 123456 | ROLE_ADMIN | 总经理 |
| zhoumin | 123456 | ROLE_HR | 人事总监 |
| zhangwei / fengxue / jiangwen / caojun | 123456 | ROLE_DEPT_MANAGER | 技术/财务/市场/销售总监 |
| liuyang 等 14 人 | 123456 | ROLE_EMPLOYEE | 普通员工 |

## 技术亮点

- **RBAC + Spring Security**:用户-角色-权限三张映射表,`@PreAuthorize("hasAuthority('...')")` 方法级鉴权,前端路由守卫 + `v-perm` 指令 + 菜单按权限显隐。
- **考勤日结定时任务(防作弊)**:每天 01:00 比对 `shift_schedule` 与 `clock_in_record`,自动计算当日状态并把「有排班零打卡」标记为旷工,写入 `attendance_daily`。
- **统计报表**:`StatisticsMapper` 自定义 `GROUP BY` 分组 SQL 计算部门出勤率,前端 ECharts 柱状图展示,支持 CSV 导出。
- **操作日志**:自定义 `@OperationLog` 注解 + AOP 切面(`aspectjweaver`)自动记录操作人/模块/方法/参数/IP/结果到 `sys_operation_log`,管理员可查看与清空。

## 常见问题

1. **启动报「表不存在」**:未执行 `schema.sql`,先建库建表再启动。
2. **人脸打卡 500/403**:需在 `application.yml` 配置有效百度密钥,且员工已录入人脸底图;未录入底图时可用「手动打卡」(仅位置,来源 MANUAL)。
3. **前端请求 404**:确认后端已启动在 8080,前端代理配置正确。
4. **手动打卡中文地址报 500**:请求体需 UTF-8 编码(浏览器/axios 默认正确);用 curl 测试时注意 Windows 终端编码,建议用经纬度或 `--data-binary @file.json`。
5. **Redis 未引入**:打卡防重改用数据库唯一索引 `UNIQUE(employee_id, work_date, clock_type)` + 代码二次校验实现,如需可后续接入 Redis。
