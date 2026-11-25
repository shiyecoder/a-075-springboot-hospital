package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.Patient;
import com.hospital.service.PatientService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Resource
    private PatientService patientService;

    @GetMapping("/page")
    public Result<Page<Patient>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String name,
                                       @RequestParam(required = false) String phone) {
        return Result.success(patientService.pageList(pageNum, pageSize, name, phone));
    }

    @GetMapping("/{id}")
    public Result<Patient> getById(@PathVariable Long id) {
        return Result.success(patientService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Patient patient) {
        patientService.save(patient);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Patient patient) {
        patientService.updateById(patient);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        patientService.removeById(id);
        return Result.success();
    }
}
