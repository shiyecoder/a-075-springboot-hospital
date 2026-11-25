package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.SysUser;
import com.hospital.mapper.SysUserMapper;
import com.hospital.util.JwtUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Service
public class SysUserService extends ServiceImpl<SysUserMapper, SysUser> {

    @Resource
    private JwtUtil jwtUtil;

    public Map<String, Object> login(String username, String password) {
        SysUser user = baseMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        String md5Pwd = DigestUtil.md5Hex(password);
        if (!md5Pwd.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        String roleCode = baseMapper.selectRoleCode(user.getId());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), roleCode != null ? roleCode : "");
        user.setPassword(null);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    public void register(SysUser user) {
        SysUser exist = baseMapper.selectByUsername(user.getUsername());
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        if (user.getRoleId() == null) {
            user.setRoleId(3L); // 默认护士角色
        }
        user.setStatus(1);
        baseMapper.insert(user);
    }

    public Page<SysUser> pageList(int pageNum, int pageSize, String name, Long roleId, Long departmentId) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.and(w -> w.like("name", name).or().like("username", name));
        }
        if (roleId != null) {
            wrapper.eq("role_id", roleId);
        }
        if (departmentId != null) {
            wrapper.eq("department_id", departmentId);
        }
        wrapper.orderByDesc("create_time");
        Page<SysUser> result = baseMapper.selectPage(page, wrapper);
        // 填充关联信息
        result.getRecords().forEach(u -> {
            SysUser detail = baseMapper.selectUserDetail(u.getId());
            if (detail != null) {
                u.setRoleName(detail.getRoleName());
                u.setDepartmentName(detail.getDepartmentName());
            }
            u.setPassword(null);
        });
        return result;
    }

    public SysUser getDetail(Long id) {
        SysUser user = baseMapper.selectUserDetail(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!DigestUtil.md5Hex(oldPassword).equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(DigestUtil.md5Hex(newPassword));
        baseMapper.updateById(update);
    }

    public void resetPassword(Long userId) {
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(DigestUtil.md5Hex("123456"));
        baseMapper.updateById(update);
    }
}
