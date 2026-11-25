package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.SysUser;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT u.*, r.name as role_name, d.name as department_name " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "LEFT JOIN department d ON u.department_id = d.id " +
            "WHERE u.id = #{id}")
    SysUser selectUserDetail(Long id);

    @Select("SELECT u.*, r.name as role_name, d.name as department_name " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "LEFT JOIN department d ON u.department_id = d.id " +
            "WHERE u.username = #{username}")
    SysUser selectByUsername(String username);

    @Select("SELECT r.code FROM sys_role r " +
            "INNER JOIN sys_user u ON u.role_id = r.id " +
            "WHERE u.id = #{userId}")
    String selectRoleCode(Long userId);

    @Select("SELECT COUNT(*) as count, r.name " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "GROUP BY u.role_id, r.name")
    List<Map<String, Object>> countByRole();
}
