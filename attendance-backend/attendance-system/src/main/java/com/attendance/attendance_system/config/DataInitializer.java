package com.attendance.attendance_system.config;

import com.attendance.attendance_system.entity.SysPermission;
import com.attendance.attendance_system.entity.SysRole;
import com.attendance.attendance_system.entity.SysRolePermission;
import com.attendance.attendance_system.entity.SysUserRole;
import com.attendance.attendance_system.entity.User;
import com.attendance.attendance_system.mapper.SysPermissionMapper;
import com.attendance.attendance_system.mapper.SysRoleMapper;
import com.attendance.attendance_system.mapper.SysRolePermissionMapper;
import com.attendance.attendance_system.mapper.SysUserRoleMapper;
import com.attendance.attendance_system.mapper.UserMapper;
import com.attendance.attendance_system.security.PermissionRegistry;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 启动初始化：幂等种子 RBAC 基础数据（角色 / 权限 / 映射）与演示账号。
 * 需先执行 schema.sql 建表。
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PermissionRegistry permissionRegistry;

    /** 角色码 -> [名称, 描述] */
    private static final Map<String, String[]> ROLE_DEFS = new LinkedHashMap<>();
    /** 权限码 -> 名称 */
    private static final Map<String, String> PERMISSION_DEFS = new LinkedHashMap<>();
    /** 角色码 -> 权限码列表 */
    private static final Map<String, String[]> ROLE_PERMISSIONS = new LinkedHashMap<>();

    static {
        ROLE_DEFS.put("ROLE_EMPLOYEE", new String[]{"员工", "打卡/请假/补卡申请，查看本人信息、考勤与薪资"});
        ROLE_DEFS.put("ROLE_DEPT_MANAGER", new String[]{"部门主管", "审批本部门申请、查看本部门考勤与员工"});
        ROLE_DEFS.put("ROLE_HR", new String[]{"系统管理员", "人事+系统管理：员工/考勤/薪资/报表 + 账号/角色/字典/公司/日志"});

        PERMISSION_DEFS.put("attendance:check", "打卡");
        PERMISSION_DEFS.put("attendance:view:own", "查看本人考勤");
        PERMISSION_DEFS.put("attendance:apply", "补卡/加班申请");
        PERMISSION_DEFS.put("leave:apply", "请假申请");
        PERMISSION_DEFS.put("leave:view:own", "查看本人申请");
        PERMISSION_DEFS.put("employee:view:own", "查看本人信息");
        PERMISSION_DEFS.put("employee:update:own", "修改本人信息");
        PERMISSION_DEFS.put("leave:approve", "审批本部门请假");
        PERMISSION_DEFS.put("attendance:exception:manage", "异常审批(补卡/加班/调休)");
        PERMISSION_DEFS.put("attendance:view:dept", "查看本部门考勤");
        PERMISSION_DEFS.put("employee:view:dept", "查看本部门员工");
        PERMISSION_DEFS.put("employee:manage", "员工管理");
        PERMISSION_DEFS.put("department:manage", "部门管理");
        PERMISSION_DEFS.put("attendance:rule:manage", "考勤规则配置");
        PERMISSION_DEFS.put("shift:manage", "排班管理");
        PERMISSION_DEFS.put("attendance:view:all", "查看全员考勤");
        PERMISSION_DEFS.put("report:export", "导出报表");
        PERMISSION_DEFS.put("user:manage", "账号管理");
        PERMISSION_DEFS.put("role:assign", "角色分配");
        PERMISSION_DEFS.put("dict:manage", "数据字典管理");
        PERMISSION_DEFS.put("dict:view", "数据字典查看");
        PERMISSION_DEFS.put("company:manage", "公司信息配置");
        PERMISSION_DEFS.put("salary:view:own", "查看个人薪资");
        PERMISSION_DEFS.put("salary:manage", "薪资管理");
        PERMISSION_DEFS.put("system:log", "日志查看");

        ROLE_PERMISSIONS.put("ROLE_EMPLOYEE", new String[]{
                "attendance:check", "attendance:view:own", "attendance:apply",
                "leave:apply", "leave:view:own", "employee:view:own", "employee:update:own",
                "salary:view:own"});
        ROLE_PERMISSIONS.put("ROLE_DEPT_MANAGER", new String[]{
                "employee:view:own", "employee:update:own",
                "leave:approve", "attendance:view:dept", "employee:view:dept"});
        ROLE_PERMISSIONS.put("ROLE_HR", new String[]{
                "employee:view:own", "employee:update:own",
                "leave:approve", "attendance:view:dept", "employee:view:dept",
                "attendance:exception:manage", "employee:manage", "department:manage",
                "attendance:rule:manage", "shift:manage", "attendance:view:all", "report:export",
                "user:manage", "role:assign",
                "dict:manage", "dict:view", "company:manage",
                "salary:manage", "system:log"});
    }

    @Override
    public void run(String... args) {
        seedRbac();
        createAccountIfAbsent("admin", "admin123", "ROLE_HR");
        createAccountIfAbsent("manager", "manager123", "ROLE_DEPT_MANAGER");
        permissionRegistry.refresh();
    }

    private void seedRbac() {
        ROLE_DEFS.forEach(this::createRoleIfAbsent);
        PERMISSION_DEFS.forEach(this::createPermissionIfAbsent);
        // 角色-权限映射：按 code 重新解析 ID，幂等建立
        ROLE_PERMISSIONS.forEach((roleCode, permCodes) -> {
            SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getCode, roleCode));
            if (role == null) {
                return;
            }
            for (String permCode : permCodes) {
                SysPermission perm = permissionMapper.selectOne(new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getCode, permCode));
                if (perm == null) {
                    continue;
                }
                Long count = rolePermissionMapper.selectCount(new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getRoleId, role.getId())
                        .eq(SysRolePermission::getPermissionId, perm.getId()));
                if (count == 0) {
                    SysRolePermission rp = new SysRolePermission();
                    rp.setRoleId(role.getId());
                    rp.setPermissionId(perm.getId());
                    rolePermissionMapper.insert(rp);
                }
            }
        });
    }

    private void createRoleIfAbsent(String code, String[] nameDesc) {
        Long count = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, code));
        if (count == 0) {
            SysRole role = new SysRole();
            role.setCode(code);
            role.setName(nameDesc[0]);
            role.setDescription(nameDesc[1]);
            roleMapper.insert(role);
        }
    }

    private void createPermissionIfAbsent(String code, String name) {
        Long count = permissionMapper.selectCount(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getCode, code));
        if (count == 0) {
            SysPermission perm = new SysPermission();
            perm.setCode(code);
            perm.setName(name);
            permissionMapper.insert(perm);
        }
    }

    private void createAccountIfAbsent(String username, String rawPassword, String roleCode) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (count > 0) {
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setStatus(1);
        userMapper.insert(user);

        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, roleCode));
        if (role != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(role.getId());
            userRoleMapper.insert(ur);
        }
    }
}
