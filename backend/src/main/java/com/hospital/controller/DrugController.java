package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.Drug;
import com.hospital.entity.DrugInbound;
import com.hospital.service.DrugService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/drug")
public class DrugController {

    @Resource
    private DrugService drugService;

    @GetMapping("/page")
    public Result<Page<Drug>> page(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String name,
                                    @RequestParam(required = false) String category) {
        return Result.success(drugService.pageList(pageNum, pageSize, name, category));
    }

    @GetMapping("/list")
    public Result<List<Drug>> list() {
        return Result.success(drugService.list());
    }

    @GetMapping("/{id}")
    public Result<Drug> getById(@PathVariable Long id) {
        return Result.success(drugService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Drug drug) {
        drugService.save(drug);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Drug drug) {
        drugService.updateById(drug);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        drugService.removeById(id);
        return Result.success();
    }

    @PostMapping("/inbound")
    public Result<?> inbound(@RequestBody DrugInbound inbound, HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId instanceof Number) {
            inbound.setOperatorId(((Number) userId).longValue());
        } else if (userId != null) {
            inbound.setOperatorId(Long.parseLong(String.valueOf(userId)));
        }
        Object username = request.getAttribute("username");
        if (username != null) {
            inbound.setOperatorName(String.valueOf(username));
        }
        drugService.inbound(inbound);
        return Result.success();
    }

    @GetMapping("/inbound/page")
    public Result<Page<DrugInbound>> inboundPage(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize,
                                                  @RequestParam(required = false) String drugName) {
        return Result.success(drugService.inboundPageList(pageNum, pageSize, drugName));
    }
}
