package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.DrugOutbound;
import com.hospital.service.DrugOutboundService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/drug-outbound")
public class DrugOutboundController {

    @Resource
    private DrugOutboundService drugOutboundService;

    @GetMapping("/page")
    public Result<Page<DrugOutbound>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String drugName,
                                            @RequestParam(required = false) String patientName) {
        return Result.success(drugOutboundService.pageList(pageNum, pageSize, drugName, patientName));
    }
}
