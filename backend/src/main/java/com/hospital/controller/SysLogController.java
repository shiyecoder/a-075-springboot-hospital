package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.SysLog;
import com.hospital.service.SysLogService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/log")
public class SysLogController {

    @Resource
    private SysLogService sysLogService;

    @GetMapping("/page")
    public Result<Page<SysLog>> page(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize,
                                      @RequestParam(required = false) String username,
                                      @RequestParam(required = false) String operation) {
        return Result.success(sysLogService.pageList(pageNum, pageSize, username, operation));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysLogService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/clear")
    public Result<?> clear() {
        sysLogService.remove(null);
        return Result.success();
    }
}
