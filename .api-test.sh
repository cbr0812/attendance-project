#!/bin/bash
BASE=http://localhost:8080
CT="Content-Type: application/json"

# 提取 JSON 字段
get() { echo "$1" | sed -E "s/.*\"$2\":\"?([^\",}]+)\"?,?.*/\1/"; }

req() {
  local label="$1"; shift
  local resp; resp=$(curl -s -w $'\n__HTTP__%{http_code}' "$@")
  local body="${resp%$'\n__HTTP__'*}"
  local http="${resp##*__HTTP__}"
  local code; code=$(echo "$body" | grep -o '"code":[0-9]*' | head -1 | cut -d: -f2)
  local msg; msg=$(echo "$body" | grep -o '"message":"[^"]*"' | head -1 | sed 's/"message":"//;s/"$//')
  echo "[$label] HTTP=$http code=${code:-?} msg=${msg:-?}"
}

echo "========== 认证模块 =========="
req "AUTH-001 登录成功" -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"admin","password":"admin123"}'
req "AUTH-002 密码错误" -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"admin","password":"wrong"}'
req "AUTH-003 用户不存在" -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"nobody","password":"123456"}'
req "AUTH-007 密码过短" -X POST "$BASE/api/auth/register" -H "$CT" -d '{"username":"short","password":"123"}'
req "AUTH-008 缺参数" -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"admin"}'

ADMIN_TOKEN=$(curl -s -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"admin","password":"admin123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
MANAGER_TOKEN=$(curl -s -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"manager","password":"manager123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
AUTH_HEADER="Authorization: Bearer $ADMIN_TOKEN"
MGR_HEADER="Authorization: Bearer $MANAGER_TOKEN"

echo ""
echo "========== 注册 =========="
REG=$(curl -s -X POST "$BASE/api/auth/register" -H "$CT" -d '{"username":"zhangsan","password":"123456"}')
echo "AUTH-005 注册成功 -> $REG"
req "AUTH-006 用户名重复" -X POST "$BASE/api/auth/register" -H "$CT" -d '{"username":"zhangsan","password":"123456"}'
EMP_USER_ID=$(get "$REG" "id")

echo ""
echo "========== 部门模块 =========="
DEPT=$(curl -s -X POST "$BASE/api/department" -H "$CT" -H "$AUTH_HEADER" -d '{"name":"研发部"}')
echo "DEPT-001 创建部门 -> $DEPT"
DEPT_ID=$(get "$DEPT" "id")
req "DEPT-002 部门名重复" -X POST "$BASE/api/department" -H "$CT" -H "$AUTH_HEADER" -d '{"name":"研发部"}'
req "DEPT-004 部门列表" -X GET "$BASE/api/department/list" -H "$AUTH_HEADER"
req "DEPT-003 非管理员创建(越权)" -X POST "$BASE/api/department" -H "$CT" -H "Authorization: Bearer $MANAGER_TOKEN" -d '{"name":"X部门"}'

echo ""
echo "========== 员工模块 =========="
# 创建主管员工记录（关联 manager 用户）
MGR_EMP=$(curl -s -X POST "$BASE/api/employee" -H "$CT" -H "$AUTH_HEADER" -d "{\"userId\":2,\"name\":\"王主管\",\"gender\":1,\"departmentId\":$DEPT_ID,\"position\":\"主管\"}")
MGR_EMP_ID=$(get "$MGR_EMP" "id")
echo "创建主管员工 -> $MGR_EMP (id=$MGR_EMP_ID)"
# 更新部门主管
curl -s -X PUT "$BASE/api/department/$DEPT_ID" -H "$CT" -H "$AUTH_HEADER" -d "{\"name\":\"研发部\",\"managerId\":$MGR_EMP_ID}" >/dev/null
# 创建员工张三
EMP=$(curl -s -X POST "$BASE/api/employee" -H "$CT" -H "$AUTH_HEADER" -d "{\"userId\":$EMP_USER_ID,\"name\":\"张三\",\"gender\":1,\"departmentId\":$DEPT_ID,\"position\":\"工程师\"}")
EMP_ID=$(get "$EMP" "id")
echo "EMP-001 创建员工 -> id=$EMP_ID"

EMP_TOKEN=$(curl -s -X POST "$BASE/api/auth/login" -H "$CT" -d '{"username":"zhangsan","password":"123456"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
EMP_HEADER="Authorization: Bearer $EMP_TOKEN"

req "EMP-002 查看本人" -X GET "$BASE/api/employee/me" -H "$EMP_HEADER"
req "EMP-004 管理员分页" -X GET "$BASE/api/employee/list?page=1&size=10&departmentId=$DEPT_ID" -H "$AUTH_HEADER"
req "EMP-007 员工访问列表(越权)" -X GET "$BASE/api/employee/list" -H "$EMP_HEADER"
req "EMP-003 员工修改本人" -X PUT "$BASE/api/employee/me" -H "$CT" -H "$EMP_HEADER" -d '{"name":"张三丰","gender":1,"phone":"13800000000","email":"zs@x.com"}'
req "EMP-009 录入人脸为空" -X POST "$BASE/api/employee/me/face" -H "$CT" -H "$EMP_HEADER" -d '{"photo":""}'
req "EMP-008 录入人脸(假base64)" -X POST "$BASE/api/employee/me/face" -H "$CT" -H "$EMP_HEADER" -d '{"photo":"data:image/jpeg;base64,AAAA"}'

echo ""
echo "========== 考勤模块 =========="
req "ATT-003 缺位置" -X POST "$BASE/api/attendance/check" -H "$CT" -H "$EMP_HEADER" -d '{"photo":"AAAA"}'
req "ATT-004 缺照片" -X POST "$BASE/api/attendance/check" -H "$CT" -H "$EMP_HEADER" -d '{"address":"北京市"}'
req "ATT-005 未录底图(假底图无法比对，此处验证流程到人脸校验)" -X POST "$BASE/api/attendance/check" -H "$CT" -H "$EMP_HEADER" -d '{"address":"北京市","photo":"AAAA"}'
req "ATT-009 我的记录" -X GET "$BASE/api/attendance/my-records?month=2026-09" -H "$EMP_HEADER"
req "ATT-010 我的汇总" -X GET "$BASE/api/attendance/summary?month=2026-09" -H "$EMP_HEADER"
req "ATT-011 管理员部门汇总" -X GET "$BASE/api/attendance/all?month=2026-09&departmentId=$DEPT_ID" -H "$AUTH_HEADER"
req "ATT-012 月份格式错误" -X GET "$BASE/api/attendance/my-records?month=2026/09" -H "$EMP_HEADER"

echo ""
echo "========== 请假模块 =========="
req "LEAVE-002 结束早于开始" -X POST "$BASE/api/leave/apply" -H "$CT" -H "$EMP_HEADER" -d '{"leaveType":"事假","startTime":"2026-09-10 18:00:00","endTime":"2026-09-10 09:00:00"}'
LEAVE=$(curl -s -X POST "$BASE/api/leave/apply" -H "$CT" -H "$EMP_HEADER" -d '{"leaveType":"事假","startTime":"2026-09-10 09:00:00","endTime":"2026-09-10 18:00:00","reason":"家中有事"}')
echo "LEAVE-001 提交请假 -> $LEAVE"
LEAVE_ID=$(get "$LEAVE" "id")
req "LEAVE-003 我的申请" -X GET "$BASE/api/leave/my" -H "$EMP_HEADER"
req "LEAVE-004 主管待审批" -X GET "$BASE/api/leave/pending" -H "$MGR_HEADER"
req "LEAVE-008 员工访问待审批(越权)" -X GET "$BASE/api/leave/pending" -H "$EMP_HEADER"
req "LEAVE-005 主管通过" -X PUT "$BASE/api/leave/approve/$LEAVE_ID" -H "$CT" -H "$MGR_HEADER" -d '{"approved":true}'
req "LEAVE-007 重复审批" -X PUT "$BASE/api/leave/approve/$LEAVE_ID" -H "$CT" -H "$MGR_HEADER" -d '{"approved":true}'

echo ""
echo "========== 安全模块 =========="
req "SEC-001 无Token" -X GET "$BASE/api/employee/me"
req "SEC-002 无效Token" -X GET "$BASE/api/employee/me" -H "Authorization: Bearer invalid.token.here"

echo ""
echo "========== 完成 =========="
