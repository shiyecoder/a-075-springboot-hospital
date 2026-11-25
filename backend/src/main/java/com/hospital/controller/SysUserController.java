package com.hospital.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.SysUser;
import com.hospital.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Resource
    private SysUserService sysUserService;

    @GetMapping("/page")
    public Result<Page<SysUser>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String name,
                                       @RequestParam(required = false) Long roleId,
                                       @RequestParam(required = false) Long departmentId) {
        return Result.success(sysUserService.pageList(pageNum, pageSize, name, roleId, departmentId));
    }

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.getDetail(id));
    }

    @GetMapping("/info")
    public Result<SysUser> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(sysUserService.getDetail(userId));
    }

    @PostMapping
    public Result<?> save(@RequestBody SysUser user) {
        user.setPassword(DigestUtil.md5Hex(user.getPassword() != null ? user.getPassword() : "123456"));
        sysUserService.save(user);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody SysUser user) {
        user.setPassword(null); // 不更新密码
        sysUserService.updateById(user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            sysUserService.updatePassword(userId, params.get("oldPassword"), params.get("newPassword"));
            return Result.success("密码修改成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/reset-password/{id}")
    public Result<?> resetPassword(@PathVariable Long id) {
        sysUserService.resetPassword(id);
        return Result.success("密码已重置为123456", null);
    }
}
