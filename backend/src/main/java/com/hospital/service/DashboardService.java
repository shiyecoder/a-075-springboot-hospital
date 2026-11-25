package com.hospital.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hospital.entity.*;
import com.hospital.mapper.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class DashboardService {

    @Resource
    private PatientMapper patientMapper;
    @Resource
    private RegistrationMapper registrationMapper;
    @Resource
    private DrugMapper drugMapper;
    @Resource
    private BillingMapper billingMapper;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private PrescriptionMapper prescriptionMapper;

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 基础统计数据
        stats.put("patientCount", patientMapper.selectCount(null));
        stats.put("doctorCount", sysUserMapper.selectCount(new QueryWrapper<SysUser>().eq("role_id", 2)));
        stats.put("todayRegistration", registrationMapper.selectCount(
                new QueryWrapper<Registration>().apply("DATE(reg_time) = CURDATE()")));
        stats.put("todayIncome", billingMapper.todayIncome());
        stats.put("drugCount", drugMapper.selectCount(new QueryWrapper<Drug>().eq("status", 1)));
        stats.put("pendingPrescription", prescriptionMapper.selectCount(
                new QueryWrapper<Prescription>().eq("status", 0)));

        return stats;
    }

    /**
     * 今日门诊量趋势（按小时）
     */
    public List<Map<String, Object>> getTodayHourlyCount() {
        return registrationMapper.todayHourlyCount();
    }

    /**
     * 各科室就诊分布（今日）
     */
    public List<Map<String, Object>> getDepartmentDistribution() {
        return registrationMapper.todayCountByDepartment();
    }

    /**
     * 近7天挂号量趋势
     */
    public List<Map<String, Object>> getLast7DaysRegistration() {
        return registrationMapper.last7DaysCount();
    }

    /**
     * 近7天收入统计
     */
    public List<Map<String, Object>> getLast7DaysIncome() {
        return billingMapper.last7DaysIncome();
    }

    /**
     * 药品库存预警
     */
    public List<Map<String, Object>> getDrugWarningStock() {
        return drugMapper.selectWarningStock();
    }

    /**
     * 收费方式分布
     */
    public List<Map<String, Object>> getPayTypeDistribution() {
        return billingMapper.countByPayType();
    }

    /**
     * 月度收入趋势
     */
    public List<Map<String, Object>> getMonthlyIncome() {
        return billingMapper.last6MonthsIncome();
    }
}
