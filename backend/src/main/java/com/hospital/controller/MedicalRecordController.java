package com.hospital.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.MedicalRecord;
import com.hospital.service.MedicalRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/medical-record")
public class MedicalRecordController {

    @Resource
    private MedicalRecordService medicalRecordService;

    @GetMapping("/page")
    public Result<Page<MedicalRecord>> page(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) String patientName,
                                             @RequestParam(required = false) String doctorName) {
        return Result.success(medicalRecordService.pageList(pageNum, pageSize, patientName, doctorName));
    }

    @GetMapping("/{id}")
    public Result<MedicalRecord> getById(@PathVariable Long id) {
        return Result.success(medicalRecordService.getById(id));
    }

    @GetMapping("/patient/{patientId}")
    public Result<List<MedicalRecord>> getByPatient(@PathVariable Long patientId) {
        QueryWrapper<MedicalRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("patient_id", patientId).orderByDesc("create_time");
        return Result.success(medicalRecordService.list(wrapper));
    }

    @PostMapping
    public Result<?> save(@RequestBody MedicalRecord record, HttpServletRequest request) {
        record.setRecordNo(medicalRecordService.generateRecordNo());
        if (record.getDoctorId() == null) {
            Object userId = request.getAttribute("userId");
            if (userId instanceof Number) {
                record.setDoctorId(((Number) userId).longValue());
            } else if (userId != null) {
                record.setDoctorId(Long.parseLong(String.valueOf(userId)));
            }
        }
        medicalRecordService.fillRelatedFields(record);
        medicalRecordService.save(record);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody MedicalRecord record) {
        if (record.getDoctorId() == null && record.getId() != null) {
            MedicalRecord old = medicalRecordService.getById(record.getId());
            if (old != null) {
                record.setDoctorId(old.getDoctorId());
            }
        }
        medicalRecordService.fillRelatedFields(record);
        medicalRecordService.updateById(record);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        medicalRecordService.removeById(id);
        return Result.success();
    }
}
