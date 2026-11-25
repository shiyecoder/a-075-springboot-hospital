package com.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.SysMenu;
import com.hospital.entity.SysRoleMenu;
import com.hospital.mapper.SysMenuMapper;
import com.hospital.mapper.SysRoleMenuMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu> {

    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    public List<SysMenu> getMenuTree(Long roleId) {
        List<SysMenu> menus;
        if (roleId != null) {
            menus = baseMapper.selectByRoleId(roleId);
        } else {
            QueryWrapper<SysMenu> wrapper = new QueryWrapper<>();
            wrapper.eq("status", 1).orderByAsc("sort_order");
            menus = baseMapper.selectList(wrapper);
        }
        return buildTree(menus, 0L);
    }

    public List<SysMenu> getAllMenuTree() {
        QueryWrapper<SysMenu> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort_order");
        List<SysMenu> menus = baseMapper.selectList(wrapper);
        return buildTree(menus, 0L);
    }

    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .peek(m -> m.setChildren(buildTree(menus, m.getId())))
                .collect(Collectors.toList());
    }

    public List<Long> getMenuIdsByRoleId(Long roleId) {
        QueryWrapper<SysRoleMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("role_id", roleId);
        return sysRoleMenuMapper.selectList(wrapper).stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());
    }

    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除原有关联
        QueryWrapper<SysRoleMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("role_id", roleId);
        sysRoleMenuMapper.delete(wrapper);
        // 重新插入
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }
        }
    }
}
