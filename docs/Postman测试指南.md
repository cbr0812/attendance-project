# Postman 测试指南与演示脚本

> 配套：[测试计划与用例](测试计划与用例.md)

## 1. Postman 环境准备

新建一个 Environment，定义两个变量：

| 变量名 | 初始值 | 说明 |
|--------|--------|------|
| `baseUrl` | `http://localhost:8080` | 后端地址 |
| `token` | （空） | 登录后自动写入的 JWT |

### 集合结构建议

```
考勤管理平台
├── 1.认证
│   ├── POST 登录        {{baseUrl}}/api/auth/login
│   └── POST 注册        {{baseUrl}}/api/auth/register
├── 2.部门
│   ├── POST 新增部门     {{baseUrl}}/api/department
│   ├── GET 部门列表      {{baseUrl}}/api/department/list
│   └── PUT/DELETE 修改删除 {{baseUrl}}/api/department/{id}
├── 3.员工
│   ├── GET 我的信息      {{baseUrl}}/api/employee/me
│   ├── PUT 修改我的信息   {{baseUrl}}/api/employee/me
│   ├── POST 录入人脸     {{baseUrl}}/api/employee/me/face
│   ├── GET 员工列表      {{baseUrl}}/api/employee/list
│   └── POST/PUT/DELETE 员工 CRUD {{baseUrl}}/api/employee[/{id}]
├── 4.考勤
│   ├── POST 打卡         {{baseUrl}}/api/attendance/check
│   ├── GET 我的记录      {{baseUrl}}/api/attendance/my-records?month=2026-09
│   ├── GET 我的汇总      {{baseUrl}}/api/attendance/summary?month=2026-09
│   └── GET 部门汇总      {{baseUrl}}/api/attendance/all?month=2026-09&departmentId=1
└── 5.请假
    ├── POST 提交申请     {{baseUrl}}/api/leave/apply
    ├── GET 我的申请      {{baseUrl}}/api/leave/my
    ├── GET 待审批        {{baseUrl}}/api/leave/pending
    └── PUT 审批          {{baseUrl}}/api/leave/approve/{id}
```

## 2. 认证与 Token 设置（核心）

**第一步：登录获取 token**

请求：`POST {{baseUrl}}/api/auth/login`
```json
{
  "username": "admin",
  "password": "admin123"
}
```

在登录请求的 **Tests** 页签写脚本，自动把 token 存到环境变量：
```js
const json = pm.response.json()
if (json.code === 200) {
    pm.environment.set('token', json.data.token)
    pm.environment.set('userId', json.data.user.id)
}
```

**第二步：后续请求携带 token**

后续所有受保护接口，在 **Authorization** 页签选择 `Bearer Token`，Token 填 `{{token}}`；
或在 **Headers** 手动加：`Authorization: Bearer {{token}}`。

> 说明：`/api/auth/login`、`/api/auth/register` 无需 token（已在 JwtAuthFilter 白名单）。

## 3. 各接口示例请求体

| 接口 | Body |
|------|------|
| 注册 | `{"username":"zhangsan","password":"123456"}` |
| 新增部门 | `{"name":"研发部"}` |
| 新增员工 | `{"userId":3,"name":"张三","gender":1,"phone":"13800000000","email":"zs@x.com","departmentId":1,"position":"工程师","hireDate":"2026-01-01"}` |
| 录入人脸 | `{"photo":"<base64图片数据>"}` |
| 打卡 | `{"latitude":39.9,"longitude":116.4,"address":"北京市海淀区","photo":"<base64图片数据>"}` |
| 提交请假 | `{"leaveType":"事假","startTime":"2026-09-10 09:00:00","endTime":"2026-09-10 18:00:00","reason":"家中有事"}` |
| 审批 | `{"approved":true,"comment":""}` 或 `{"approved":false,"comment":"理由"}` |

## 4. 完整演示脚本

> 前置：已执行 `schema.sql` 建表、已启动后端、已配置百度人脸密钥（打卡步骤需要）。
> 流程中 `token_admin`、`deptId`、`managerEmployeeId` 等为占位符，用上一步响应中的真实值替换。

### 步骤 1：管理员登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```
→ 取出 `data.token` 记为 `token_admin`，`data.user.id` 记为 `adminUserId`。

### 步骤 2：创建部门
```bash
curl -X POST http://localhost:8080/api/department \
  -H "Authorization: Bearer ${token_admin}" \
  -H "Content-Type: application/json" \
  -d '{"name":"研发部"}'
```
→ 取出 `data.id` 记为 `deptId`。

### 步骤 3：主管登录（获取主管 userId）
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"manager","password":"manager123"}'
```
→ 取出 `data.user.id` 记为 `managerUserId`，`data.token` 记为 `token_manager`。

### 步骤 4：创建主管的员工记录
```bash
curl -X POST http://localhost:8080/api/employee \
  -H "Authorization: Bearer ${token_admin}" \
  -H "Content-Type: application/json" \
  -d "{\"userId\":${managerUserId},\"name\":\"王主管\",\"gender\":1,\"departmentId\":${deptId},\"position\":\"主管\"}"
```
→ 取出 `data.id` 记为 `managerEmployeeId`。

### 步骤 5：把主管设为部门负责人（部门隔离依据）
```bash
curl -X PUT http://localhost:8080/api/department/${deptId} \
  -H "Authorization: Bearer ${token_admin}" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"研发部\",\"managerId\":${managerEmployeeId}}"
```

### 步骤 6：注册员工账号
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'
```
→ 取出 `data.id` 记为 `employeeUserId`。

### 步骤 7：创建员工记录
```bash
curl -X POST http://localhost:8080/api/employee \
  -H "Authorization: Bearer ${token_admin}" \
  -H "Content-Type: application/json" \
  -d "{\"userId\":${employeeUserId},\"name\":\"张三\",\"gender\":1,\"departmentId\":${deptId},\"position\":\"工程师\"}"
```

### 步骤 8：员工登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}'
```
→ 取出 `data.token` 记为 `token_employee`。

### 步骤 9：录入人脸底图（打卡前置）
```bash
curl -X POST http://localhost:8080/api/employee/me/face \
  -H "Authorization: Bearer ${token_employee}" \
  -H "Content-Type: application/json" \
  -d '{"photo":"<张三真实人脸照片base64>"}'
```

### 步骤 10：员工打卡（位置 + 人脸同时验证）
```bash
curl -X POST http://localhost:8080/api/attendance/check \
  -H "Authorization: Bearer ${token_employee}" \
  -H "Content-Type: application/json" \
  -d '{"latitude":39.9,"longitude":116.4,"address":"北京市海淀区","photo":"<张三本人照片base64>"}'
```
> 打卡两次：第一次为上班（`checkInTime`），第二次为下班（`checkOutTime`）。

### 步骤 11：员工提交请假
```bash
curl -X POST http://localhost:8080/api/leave/apply \
  -H "Authorization: Bearer ${token_employee}" \
  -H "Content-Type: application/json" \
  -d '{"leaveType":"事假","startTime":"2026-09-10 09:00:00","endTime":"2026-09-10 18:00:00","reason":"家中有事"}'
```
→ 取出 `data.id` 记为 `leaveId`。

### 步骤 12：主管登录并审批
```bash
curl -X PUT http://localhost:8080/api/leave/approve/${leaveId} \
  -H "Authorization: Bearer ${token_manager}" \
  -H "Content-Type: application/json" \
  -d '{"approved":true}'
```

### 步骤 13：员工查看考勤汇总
```bash
curl -X GET "http://localhost:8080/api/attendance/summary?month=2026-09" \
  -H "Authorization: Bearer ${token_employee}"
```
→ 返回出勤天数、迟到、早退、缺卡次数。

---

## 5. 备注

1. **人脸打卡强依赖百度 API 与真实照片**：若仅想验证「位置+流程」，可临时在 `AttendanceServiceImpl.check` 中注释掉 `faceRecognitionService.match(...)` 校验，改由「照片非空」代替。
2. 所有接口统一响应结构 `{code, message, data}`，`code=200` 为成功；业务错误由 `message` 说明；未登录/无权限分别为 HTTP 401 / `code=403`。
