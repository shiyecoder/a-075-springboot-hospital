package com.hospital.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.Department;
import com.hospital.service.DepartmentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Resource
    private DepartmentService departmentService;

    @GetMapping("/page")
    public Result<Page<Department>> page(@RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "10") int pageSize,
                                          @RequestParam(required = false) String name) {
        Page<Department> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like("name", name);
        }
        wrapper.orderByAsc("sort_order");
        return Result.success(departmentService.page(page, wrapper));
    }

    @GetMapping("/list")
    public Result<List<Department>> list() {
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1).orderByAsc("sort_order");
        return Result.success(departmentService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        return Result.success(departmentService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Department department) {
        departmentService.save(department);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Department department) {
        departmentService.updateById(department);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        departmentService.removeById(id);
        return Result.success();
    }
}
