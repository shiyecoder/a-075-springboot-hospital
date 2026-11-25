package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.Billing;
import com.hospital.service.BillingService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    @Resource
    private BillingService billingService;

    @GetMapping("/page")
    public Result<Page<Billing>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String patientName,
                                       @RequestParam(required = false) Integer status) {
        return Result.success(billingService.pageList(pageNum, pageSize, patientName, status));
    }

    @GetMapping("/{id}")
    public Result<Billing> getById(@PathVariable Long id) {
        return Result.success(billingService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Billing billing) {
        try {
            billingService.saveBilling(billing);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/pay")
    public Result<?> pay(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        try {
            billingService.pay(id, params.get("payType"));
            return Result.success("收费成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        billingService.removeById(id);
        return Result.success();
    }
}
