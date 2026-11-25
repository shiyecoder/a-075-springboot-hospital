package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Department;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Patient;
import com.hospital.entity.SysUser;
import com.hospital.mapper.DepartmentMapper;
import com.hospital.mapper.MedicalRecordMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MedicalRecordService extends ServiceImpl<MedicalRecordMapper, MedicalRecord> {

    @Resource
    private PatientMapper patientMapper;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private DepartmentMapper departmentMapper;

    public Page<MedicalRecord> pageList(int pageNum, int pageSize, String patientName, String doctorName) {
        Page<MedicalRecord> page = new Page<>(pageNum, pageSize);
        QueryWrapper<MedicalRecord> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(patientName)) {
            wrapper.like("patient_name", patientName);
        }
        if (StrUtil.isNotBlank(doctorName)) {
            wrapper.like("doctor_name", doctorName);
        }
        wrapper.orderByDesc("create_time");
        return baseMapper.selectPage(page, wrapper);
    }

    public String generateRecordNo() {
        String prefix = "MR" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        QueryWrapper<MedicalRecord> wrapper = new QueryWrapper<>();
        wrapper.likeRight("record_no", prefix);
        wrapper.orderByDesc("record_no");
        wrapper.last("LIMIT 1");
        MedicalRecord last = baseMapper.selectOne(wrapper);
        int seq = 1;
        if (last != null) {
            String lastNo = last.getRecordNo();
            seq = Integer.parseInt(lastNo.substring(lastNo.length() - 3)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }

    public void fillRelatedFields(MedicalRecord record) {
        if (record == null) {
            return;
        }
        if (record.getPatientId() != null) {
            Patient patient = patientMapper.selectById(record.getPatientId());
            if (patient != null) {
                record.setPatientName(patient.getName());
            }
        }
        if (record.getDoctorId() != null) {
            SysUser doctor = sysUserMapper.selectById(record.getDoctorId());
            if (doctor != null) {
                record.setDoctorName(StrUtil.blankToDefault(doctor.getName(), doctor.getUsername()));
                if (doctor.getDepartmentId() != null) {
                    Department department = departmentMapper.selectById(doctor.getDepartmentId());
                    if (department != null) {
                        record.setDepartmentName(department.getName());
                    }
                }
            }
        }
    }
}
