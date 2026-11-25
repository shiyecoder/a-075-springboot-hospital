package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Department;
import com.hospital.entity.Patient;
import com.hospital.entity.Registration;
import com.hospital.entity.SysUser;
import com.hospital.mapper.DepartmentMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.mapper.RegistrationMapper;
import com.hospital.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class RegistrationService extends ServiceImpl<RegistrationMapper, Registration> {

    @Resource
    private PatientMapper patientMapper;
    @Resource
    private DepartmentMapper departmentMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    public Page<Registration> pageList(int pageNum, int pageSize, String patientName, Integer status, Long departmentId) {
        Page<Registration> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(patientName)) {
            wrapper.like("patient_name", patientName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        if (departmentId != null) {
            wrapper.eq("department_id", departmentId);
        }
        wrapper.orderByDesc("create_time");
        return baseMapper.selectPage(page, wrapper);
    }

    public String generateRegNo() {
        String prefix = "REG" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        wrapper.likeRight("reg_no", prefix);
        wrapper.orderByDesc("reg_no");
        wrapper.last("LIMIT 1");
        Registration last = baseMapper.selectOne(wrapper);
        int seq = 1;
        if (last != null) {
            String lastNo = last.getRegNo();
            seq = Integer.parseInt(lastNo.substring(lastNo.length() - 3)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }

    public void fillRelatedFields(Registration registration) {
        if (registration == null) {
            return;
        }
        if (registration.getPatientId() != null) {
            Patient patient = patientMapper.selectById(registration.getPatientId());
            if (patient != null) {
                registration.setPatientName(patient.getName());
            }
        }
        if (registration.getDepartmentId() != null) {
            Department department = departmentMapper.selectById(registration.getDepartmentId());
            if (department != null) {
                registration.setDepartmentName(department.getName());
            }
        }
        if (registration.getDoctorId() != null) {
            SysUser doctor = sysUserMapper.selectById(registration.getDoctorId());
            if (doctor != null) {
                registration.setDoctorName(StrUtil.blankToDefault(doctor.getName(), doctor.getUsername()));
            }
        }
        if (registration.getFee() == null) {
            registration.setFee(BigDecimal.ZERO);
        }
    }
}
