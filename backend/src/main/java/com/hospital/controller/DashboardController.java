package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(dashboardService.getStatistics());
    }

    @GetMapping("/charts")
    public Result<Map<String, Object>> charts() {
        Map<String, Object> data = new HashMap<>();
        data.put("todayHourly", dashboardService.getTodayHourlyCount());
        data.put("departmentDistribution", dashboardService.getDepartmentDistribution());
        data.put("last7DaysRegistration", dashboardService.getLast7DaysRegistration());
        data.put("last7DaysIncome", dashboardService.getLast7DaysIncome());
        data.put("drugWarning", dashboardService.getDrugWarningStock());
        data.put("payTypeDistribution", dashboardService.getPayTypeDistribution());
        data.put("monthlyIncome", dashboardService.getMonthlyIncome());
        return Result.success(data);
    }
}
